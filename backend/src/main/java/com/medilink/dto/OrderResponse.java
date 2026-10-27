package com.medilink.dto;

import com.medilink.model.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {
    private Long id;
    private String status;
    private BigDecimal totalPrice;
    private BigDecimal gstAmount;
    private BigDecimal deliveryCharge;
    private String couponCode;
    private BigDecimal discountAmount;
    private String deliveryAddress;
    private String paymentMethod;
    private String paymentStatus;
    private String deliveryOtp;
    private LocalDateTime createdAt;
    private PharmacyResponse pharmacy;
    private UserResponse patient;
    private UserResponse deliveryPartner;
    private List<OrderItemResponse> items;

    public OrderResponse() {}

    public OrderResponse(Order order, List<OrderItemResponse> items) {
        this.id = order.getId();
        this.status = order.getStatus();
        this.totalPrice = order.getTotalPrice();
        this.gstAmount = order.getGstAmount();
        this.deliveryCharge = order.getDeliveryCharge();
        this.couponCode = order.getCouponCode();
        this.discountAmount = order.getDiscountAmount();
        this.deliveryAddress = order.getDeliveryAddress();
        this.paymentMethod = order.getPaymentMethod();
        this.paymentStatus = order.getPaymentStatus();
        this.deliveryOtp = order.getDeliveryOtp();
        this.createdAt = order.getCreatedAt();
        this.items = items;

        if (order.getPharmacy() != null) {
            this.pharmacy = new PharmacyResponse(order.getPharmacy());
        }
        if (order.getPatient() != null) {
            this.patient = new UserResponse(order.getPatient());
        }
        if (order.getDeliveryPartner() != null) {
            this.deliveryPartner = new UserResponse(order.getDeliveryPartner());
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public BigDecimal getGstAmount() { return gstAmount; }
    public void setGstAmount(BigDecimal gstAmount) { this.gstAmount = gstAmount; }

    public BigDecimal getDeliveryCharge() { return deliveryCharge; }
    public void setDeliveryCharge(BigDecimal deliveryCharge) { this.deliveryCharge = deliveryCharge; }

    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }

    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String address) { this.deliveryAddress = address; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getDeliveryOtp() { return deliveryOtp; }
    public void setDeliveryOtp(String deliveryOtp) { this.deliveryOtp = deliveryOtp; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public PharmacyResponse getPharmacy() { return pharmacy; }
    public void setPharmacy(PharmacyResponse pharmacy) { this.pharmacy = pharmacy; }

    public UserResponse getPatient() { return patient; }
    public void setPatient(UserResponse patient) { this.patient = patient; }

    public UserResponse getDeliveryPartner() { return deliveryPartner; }
    public void setDeliveryPartner(UserResponse deliveryPartner) { this.deliveryPartner = deliveryPartner; }

    public List<OrderItemResponse> getItems() { return items; }
    public void setItems(List<OrderItemResponse> items) { this.items = items; }
}
