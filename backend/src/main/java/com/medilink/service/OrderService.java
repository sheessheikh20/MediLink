package com.medilink.service;

import com.medilink.dto.*;
import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.exception.UnauthorizedException;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PrescriptionItemRepository prescriptionItemRepository;

    @Autowired
    private WalletService walletService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private ProcurementService procurementService;

    @Autowired
    private com.medilink.core.events.EventPublisher eventPublisher;

    @Transactional
    public OrderResponse createOrder(OrderRequest request, User patient) {
        Pharmacy pharmacy = pharmacyRepository.findById(request.getPharmacyId())
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found"));

        BigDecimal itemsSubtotal = BigDecimal.ZERO;
        List<OrderItem> orderItemsToSave = new ArrayList<>();
        List<Inventory> stocksToUpdate = new ArrayList<>();

        for (OrderRequest.Item itemReq : request.getItems()) {
            List<Inventory> stocks = inventoryRepository.findByPharmacyIdAndMedicineId(
                    request.getPharmacyId(), itemReq.getMedicineId());

            if (stocks.isEmpty()) {
                throw new BadRequestException("Medicine ID " + itemReq.getMedicineId() + " is not in store inventory");
            }

            Inventory targetStock = stocks.stream()
                    .filter(s -> s.getQuantity() >= itemReq.getQuantity())
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException("Insufficient quantity for medicine ID " + itemReq.getMedicineId()));

            // Prescription check
            if (targetStock.getMedicine().getIsPrescriptionRequired()) {
                List<Prescription> userApprovedPrescriptions = prescriptionRepository.findByPatientIdOrderByCreatedAtDesc(patient.getId());
                boolean hasApprovedPrescriptionForMed = userApprovedPrescriptions.stream()
                        .filter(p -> "APPROVED".equalsIgnoreCase(p.getStatus()))
                        .flatMap(p -> prescriptionItemRepository.findByPrescriptionId(p.getId()).stream())
                        .anyMatch(item -> item.getMedicineName().toLowerCase().contains(targetStock.getMedicine().getName().toLowerCase()) 
                                       || targetStock.getMedicine().getName().toLowerCase().contains(item.getMedicineName().toLowerCase()));

                if (!hasApprovedPrescriptionForMed) {
                    throw new BadRequestException("Prescription required for medicine: " + targetStock.getMedicine().getName() + ". Please upload your prescription first.");
                }
            }

            // Price calculation with discount
            BigDecimal discountFactor = BigDecimal.ONE.subtract(
                    targetStock.getDiscountPercentage().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
            );
            BigDecimal unitPrice = targetStock.getSellingPrice().multiply(discountFactor).setScale(2, RoundingMode.HALF_UP);
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            itemsSubtotal = itemsSubtotal.add(itemTotal);

            // Decrement inventory stock hold immediately
            targetStock.setQuantity(targetStock.getQuantity() - itemReq.getQuantity());
            stocksToUpdate.add(targetStock);

            OrderItem orderItem = new OrderItem(null, targetStock.getMedicine(), itemReq.getQuantity(), unitPrice);
            orderItemsToSave.add(orderItem);
        }

        // Apply coupon code discount maps
        BigDecimal discountAmt = BigDecimal.ZERO;
        if (request.getCouponCode() != null) {
            String code = request.getCouponCode().toUpperCase().trim();
            if ("MEDILINK10".equals(code)) {
                discountAmt = itemsSubtotal.multiply(BigDecimal.valueOf(0.10)).setScale(2, RoundingMode.HALF_UP);
            } else if ("HEALTH20".equals(code)) {
                discountAmt = itemsSubtotal.multiply(BigDecimal.valueOf(0.20)).setScale(2, RoundingMode.HALF_UP);
            }
        }
        BigDecimal discountedSubtotal = itemsSubtotal.subtract(discountAmt);

        // Tax calculation: GST 18%
        BigDecimal gstAmount = discountedSubtotal.multiply(BigDecimal.valueOf(0.18)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal deliveryCharge = BigDecimal.valueOf(5.00); // flat delivery charge
        BigDecimal totalPrice = discountedSubtotal.add(gstAmount).add(deliveryCharge).setScale(2, RoundingMode.HALF_UP);

        // Deduct quantities
        for (Inventory stock : stocksToUpdate) {
            Inventory savedStock = inventoryRepository.save(stock);
            if (savedStock.getQuantity() <= savedStock.getLowStockThreshold()) {
                procurementService.triggerAutoProcurement(
                        pharmacy.getId(),
                        savedStock.getMedicine().getId(),
                        savedStock.getQuantity(),
                        savedStock.getLowStockThreshold()
                );
            }
        }

        // Generate delivery OTP: random 4-digit code
        String deliveryOtp = String.valueOf(1000 + new Random().nextInt(9000));

        Order order = new Order(
                patient,
                pharmacy,
                totalPrice,
                gstAmount,
                deliveryCharge,
                request.getCouponCode(),
                discountAmt,
                request.getDeliveryAddress(),
                request.getPaymentMethod(),
                deliveryOtp
        );

        // Process wallet payments
        if ("WALLET".equalsIgnoreCase(request.getPaymentMethod())) {
            walletService.debitWallet(patient, totalPrice, "Payment for order number checkout holds");
            order.setPaymentStatus("PAID");
        }

        Order savedOrder = orderRepository.save(order);

        // Save order items
        for (OrderItem oi : orderItemsToSave) {
            oi.setOrder(savedOrder);
            orderItemRepository.save(oi);
        }

        // Publish OrderPlacedEvent
        eventPublisher.publish(new com.medilink.core.events.OrderPlacedEvent(
                patient.getId(),
                savedOrder.getId(),
                patient.getId(),
                pharmacy.getId(),
                totalPrice,
                savedOrder.getPaymentMethod(),
                savedOrder.getPaymentStatus()
        ));

        // Publish PaymentCompletedEvent if paid via Wallet
        if ("PAID".equalsIgnoreCase(savedOrder.getPaymentStatus())) {
            eventPublisher.publish(new com.medilink.core.events.PaymentCompletedEvent(
                    patient.getId(),
                    savedOrder.getId(),
                    patient.getId(),
                    totalPrice,
                    "Payment for order ID: " + savedOrder.getId()
            ));
        }

        // Notify client
        Notification pNote = new Notification(
                patient,
                "Order Placed",
                "Your order ID " + savedOrder.getId() + " has been placed. Payment: " + savedOrder.getPaymentStatus() + ".",
                "BOOKING"
        );
        notificationRepository.save(pNote);

        // Notify pharmacy owner
        Notification oNote = new Notification(
                pharmacy.getOwner(),
                "New Order Received",
                "Order ID " + savedOrder.getId() + " received. Status: PENDING.",
                "BOOKING"
        );
        notificationRepository.save(oNote);

        auditLogService.logEvent(patient, "ORDER_CREATE", null, null,
                "Created order ID: " + savedOrder.getId() + " total: $" + totalPrice);

        List<OrderItemResponse> itemResponses = orderItemsToSave.stream()
                .map(OrderItemResponse::new)
                .collect(Collectors.toList());

        return new OrderResponse(savedOrder, itemResponses);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, String status, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        // Validate transitions and role access
        if (order.getPharmacy().getOwner().getId().equals(user.getId()) || user.getRole() == Role.ADMIN) {
            order.setStatus(status.toUpperCase());
        } else {
            throw new UnauthorizedException("Unauthorized access to modify order status");
        }

        // If order goes to cancelled, refund wallet payment and restore stock holds
        if ("CANCELLED".equalsIgnoreCase(status) || "REFUNDED".equalsIgnoreCase(status)) {
            if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) {
                walletService.creditWallet(order.getPatient(), order.getTotalPrice(), "Refund for cancelled order ID: " + orderId);
                order.setPaymentStatus("REFUNDED");
            }
            // Restore stocks
            List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
            for (OrderItem oi : items) {
                List<Inventory> stocks = inventoryRepository.findByPharmacyIdAndMedicineId(
                        order.getPharmacy().getId(), oi.getMedicine().getId());
                if (!stocks.isEmpty()) {
                    Inventory stock = stocks.get(0);
                    stock.setQuantity(stock.getQuantity() + oi.getQuantity());
                    inventoryRepository.save(stock);
                }
            }
        }

        Order saved = orderRepository.save(order);
        List<OrderItemResponse> itemResponses = orderItemRepository.findByOrderId(orderId)
                .stream().map(OrderItemResponse::new).collect(Collectors.toList());

        // Notify patient
        Notification note = new Notification(
                order.getPatient(),
                "Order Status Updated",
                "Your order ID " + orderId + " is now: " + status,
                "BOOKING"
        );
        notificationRepository.save(note);

        auditLogService.logEvent(user, "ORDER_STATUS_UPDATE", null, null,
                "Updated status of order ID: " + orderId + " to: " + status);

        return new OrderResponse(saved, itemResponses);
    }

    @Transactional
    public OrderResponse acceptDelivery(Long orderId, User deliveryPartner) {
        if (deliveryPartner.getRole() != Role.DELIVERY_PARTNER && deliveryPartner.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Only delivery partners can accept orders");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!"READY".equalsIgnoreCase(order.getStatus())) {
            throw new BadRequestException("Order is not ready for pickup (Status: " + order.getStatus() + ")");
        }

        order.setDeliveryPartner(deliveryPartner);
        order.setStatus("OUT_FOR_DELIVERY");
        Order saved = orderRepository.save(order);

        List<OrderItemResponse> itemResponses = orderItemRepository.findByOrderId(orderId)
                .stream().map(OrderItemResponse::new).collect(Collectors.toList());

        Notification note = new Notification(
                order.getPatient(),
                "Order Dispatched",
                "Your order ID " + orderId + " is out for delivery by " + deliveryPartner.getName(),
                "BOOKING"
        );
        notificationRepository.save(note);

        auditLogService.logEvent(deliveryPartner, "ORDER_DELIVERY_ACCEPT", null, null,
                "Claimed delivery dispatch for order ID: " + orderId);

        return new OrderResponse(saved, itemResponses);
    }

    @Transactional
    public OrderResponse verifyDeliveryOtp(Long orderId, String otp, User deliveryPartner) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getDeliveryPartner() == null || !order.getDeliveryPartner().getId().equals(deliveryPartner.getId())) {
            throw new UnauthorizedException("Unauthorized access to this order delivery transaction");
        }

        if (!order.getDeliveryOtp().equals(otp)) {
            throw new BadRequestException("Incorrect delivery OTP verification code");
        }

        order.setStatus("DELIVERED");
        if ("COD".equalsIgnoreCase(order.getPaymentMethod())) {
            order.setPaymentStatus("PAID");
        }
        Order saved = orderRepository.save(order);

        // Credit delivery partner's wallet with delivery commission ($4.00)
        walletService.creditWallet(deliveryPartner, BigDecimal.valueOf(4.00), "Earnings for delivery order ID: " + orderId);

        List<OrderItemResponse> itemResponses = orderItemRepository.findByOrderId(orderId)
                .stream().map(OrderItemResponse::new).collect(Collectors.toList());

        Notification note = new Notification(
                order.getPatient(),
                "Order Delivered",
                "Your order ID " + orderId + " has been successfully delivered.",
                "BOOKING"
        );
        notificationRepository.save(note);

        auditLogService.logEvent(deliveryPartner, "ORDER_DELIVERY_COMPLETE", null, null,
                "Verified OTP and completed delivery of order ID: " + orderId);

        return new OrderResponse(saved, itemResponses);
    }

    public List<OrderResponse> getPatientOrders(Long patientId) {
        return orderRepository.findByPatientIdOrderByCreatedAtDesc(patientId).stream()
                .map(o -> {
                    List<OrderItemResponse> items = orderItemRepository.findByOrderId(o.getId())
                            .stream().map(OrderItemResponse::new).collect(Collectors.toList());
                    return new OrderResponse(o, items);
                }).collect(Collectors.toList());
    }

    public List<OrderResponse> getPharmacyOrders(Long pharmacyId) {
        return orderRepository.findByPharmacyIdOrderByCreatedAtDesc(pharmacyId).stream()
                .map(o -> {
                    List<OrderItemResponse> items = orderItemRepository.findByOrderId(o.getId())
                            .stream().map(OrderItemResponse::new).collect(Collectors.toList());
                    return new OrderResponse(o, items);
                }).collect(Collectors.toList());
    }

    public List<OrderResponse> getPendingDeliveryOrders() {
        return orderRepository.findByStatusAndDeliveryPartnerIsNullOrderByCreatedAtDesc("READY").stream()
                .map(o -> {
                    List<OrderItemResponse> items = orderItemRepository.findByOrderId(o.getId())
                            .stream().map(OrderItemResponse::new).collect(Collectors.toList());
                    return new OrderResponse(o, items);
                }).collect(Collectors.toList());
    }

    public List<OrderResponse> getPartnerDeliveries(Long partnerId) {
        return orderRepository.findByDeliveryPartnerIdOrderByCreatedAtDesc(partnerId).stream()
                .map(o -> {
                    List<OrderItemResponse> items = orderItemRepository.findByOrderId(o.getId())
                            .stream().map(OrderItemResponse::new).collect(Collectors.toList());
                    return new OrderResponse(o, items);
                }).collect(Collectors.toList());
    }

    @Transactional
    public void cancelExpiredOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null && "PENDING".equalsIgnoreCase(order.getStatus())) {
            order.setStatus("CANCELLED");
            orderRepository.save(order);
            // Restore inventory
            List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
            for (OrderItem oi : items) {
                List<Inventory> stocks = inventoryRepository.findByPharmacyIdAndMedicineId(
                        order.getPharmacy().getId(), oi.getMedicine().getId());
                if (!stocks.isEmpty()) {
                    Inventory stock = stocks.get(0);
                    stock.setQuantity(stock.getQuantity() + oi.getQuantity());
                    inventoryRepository.save(stock);
                }
            }
            // Notify client
            Notification note = new Notification(
                    order.getPatient(),
                    "Order Cancelled",
                    "Your unpaid order ID " + orderId + " has been cancelled automatically due to payment timeout.",
                    "BOOKING"
            );
            notificationRepository.save(note);
            auditLogService.logEvent(null, "ORDER_AUTO_CANCEL", null, null, "Auto-cancelled expired order ID: " + orderId);
        }
    }
}
