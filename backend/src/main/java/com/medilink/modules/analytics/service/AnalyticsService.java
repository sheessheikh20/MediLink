package com.medilink.modules.analytics.service;

import com.medilink.modules.analytics.dto.AdminAnalyticsResponse;
import com.medilink.modules.analytics.dto.OwnerAnalyticsResponse;
import com.medilink.modules.analytics.dto.SupplierAnalyticsResponse;
import com.medilink.model.User;
import com.medilink.repository.UserRepository;
import com.medilink.repository.PharmacyRepository;
import com.medilink.repository.OrderRepository;
import com.medilink.repository.ReservationRepository;
import com.medilink.repository.PrescriptionRepository;
import com.medilink.repository.InventoryRepository;
import com.medilink.repository.PurchaseOrderRepository;
import com.medilink.repository.SupplierRepository;
import com.medilink.modules.doctor.repository.AppointmentRepository;
import com.medilink.modules.laboratory.repository.LabBookingRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * All analytics are computed via server-side JPQL aggregation.
 * No in-memory counting — every metric is a single DB query.
 */
@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    @PersistenceContext
    private EntityManager em;

    private final UserRepository userRepo;
    private final PharmacyRepository pharmacyRepo;
    private final OrderRepository orderRepo;
    private final ReservationRepository reservationRepo;
    private final PrescriptionRepository prescriptionRepo;
    private final InventoryRepository inventoryRepo;
    private final PurchaseOrderRepository poRepo;
    private final SupplierRepository supplierRepo;
    private final AppointmentRepository appointmentRepo;
    private final LabBookingRepository labBookingRepo;

    public AnalyticsService(UserRepository userRepo,
                            PharmacyRepository pharmacyRepo,
                            OrderRepository orderRepo,
                            ReservationRepository reservationRepo,
                            PrescriptionRepository prescriptionRepo,
                            InventoryRepository inventoryRepo,
                            PurchaseOrderRepository poRepo,
                            SupplierRepository supplierRepo,
                            AppointmentRepository appointmentRepo,
                            LabBookingRepository labBookingRepo) {
        this.userRepo = userRepo;
        this.pharmacyRepo = pharmacyRepo;
        this.orderRepo = orderRepo;
        this.reservationRepo = reservationRepo;
        this.prescriptionRepo = prescriptionRepo;
        this.inventoryRepo = inventoryRepo;
        this.poRepo = poRepo;
        this.supplierRepo = supplierRepo;
        this.appointmentRepo = appointmentRepo;
        this.labBookingRepo = labBookingRepo;
    }

    // ════════════════════════════════════════════════════════════════════════
    // ADMIN ANALYTICS
    // ════════════════════════════════════════════════════════════════════════

    @Cacheable(value = "adminAnalytics")
    public AdminAnalyticsResponse getAdminAnalytics() {
        AdminAnalyticsResponse res = new AdminAnalyticsResponse();

        // ── KPIs ────────────────────────────────────────────────────────────
        res.setTotalUsers(count("SELECT COUNT(u) FROM User u"));
        res.setTotalPharmacies(count("SELECT COUNT(p) FROM Pharmacy p"));
        res.setVerifiedPharmacies(count("SELECT COUNT(p) FROM Pharmacy p WHERE p.isVerified = true"));
        res.setTotalOrders(count("SELECT COUNT(o) FROM Order o"));
        res.setTotalPrescriptions(count("SELECT COUNT(p) FROM Prescription p"));
        res.setTotalAppointments(count("SELECT COUNT(a) FROM Appointment a"));
        res.setTotalLabBookings(count("SELECT COUNT(lb) FROM LabBooking lb"));

        BigDecimal revenue = (BigDecimal) em.createQuery(
                "SELECT COALESCE(SUM(o.totalPrice), 0) FROM Order o WHERE o.paymentStatus = 'PAID'")
                .getSingleResult();
        res.setTotalRevenue(revenue);

        // ── Monthly trends (last 6 months) ─────────────────────────────────
        res.setMonthlyUserGrowth(buildMonthlyCountSeries(
                "SELECT FUNCTION('MONTH', u.createdAt), FUNCTION('YEAR', u.createdAt), COUNT(u) " +
                "FROM User u WHERE u.createdAt >= :from GROUP BY FUNCTION('YEAR', u.createdAt), FUNCTION('MONTH', u.createdAt) " +
                "ORDER BY FUNCTION('YEAR', u.createdAt), FUNCTION('MONTH', u.createdAt)"));

        res.setMonthlyOrderVolume(buildMonthlyCountSeries(
                "SELECT FUNCTION('MONTH', o.createdAt), FUNCTION('YEAR', o.createdAt), COUNT(o) " +
                "FROM Order o WHERE o.createdAt >= :from GROUP BY FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt) " +
                "ORDER BY FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt)"));

        res.setMonthlyRevenue(buildMonthlySumSeries(
                "SELECT FUNCTION('MONTH', o.createdAt), FUNCTION('YEAR', o.createdAt), COALESCE(SUM(o.totalPrice), 0) " +
                "FROM Order o WHERE o.paymentStatus = 'PAID' AND o.createdAt >= :from " +
                "GROUP BY FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt) " +
                "ORDER BY FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt)"));

        // ── Status distributions ────────────────────────────────────────────
        res.setOrderStatusDistribution(buildStatusDistribution(
                "SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status"));
        res.setPaymentMethodDistribution(buildStatusDistribution(
                "SELECT o.paymentMethod, COUNT(o) FROM Order o GROUP BY o.paymentMethod"));
        res.setPrescriptionStatusDistribution(buildStatusDistribution(
                "SELECT p.status, COUNT(p) FROM Prescription p GROUP BY p.status"));
        res.setAppointmentStatusDistribution(buildStatusDistribution(
                "SELECT a.status, COUNT(a) FROM Appointment a GROUP BY a.status"));
        res.setLabBookingStatusDistribution(buildStatusDistribution(
                "SELECT lb.status, COUNT(lb) FROM LabBooking lb GROUP BY lb.status"));

        // ── Leaderboards ────────────────────────────────────────────────────
        List<Object[]> topPharmacies = em.createQuery(
                "SELECT p.name, COUNT(o) as orderCount FROM Order o JOIN o.pharmacy p " +
                "GROUP BY p.id, p.name ORDER BY orderCount DESC", Object[].class)
                .setMaxResults(5).getResultList();
        res.setTopPharmaciesByOrders(toNameValueList(topPharmacies, "pharmacy", "orders"));

        List<Object[]> topMeds = em.createQuery(
                "SELECT m.name, SUM(i.quantity) as stock FROM Inventory i JOIN i.medicine m " +
                "GROUP BY m.id, m.name ORDER BY stock DESC", Object[].class)
                .setMaxResults(5).getResultList();
        res.setTopMedicinesByStock(toNameValueList(topMeds, "medicine", "stock"));

        return res;
    }

    // ════════════════════════════════════════════════════════════════════════
    // OWNER ANALYTICS
    // ════════════════════════════════════════════════════════════════════════

    @Cacheable(value = "ownerAnalytics", key = "#pharmacyId")
    public OwnerAnalyticsResponse getOwnerAnalytics(Long pharmacyId) {
        OwnerAnalyticsResponse res = new OwnerAnalyticsResponse();

        // ── KPIs ────────────────────────────────────────────────────────────
        long totalOrders = (Long) em.createQuery(
                "SELECT COUNT(o) FROM Order o WHERE o.pharmacy.id = :pid")
                .setParameter("pid", pharmacyId).getSingleResult();
        res.setTotalOrders(totalOrders);

        BigDecimal revenue = (BigDecimal) em.createQuery(
                "SELECT COALESCE(SUM(o.totalPrice), 0) FROM Order o WHERE o.pharmacy.id = :pid AND o.paymentStatus = 'PAID'")
                .setParameter("pid", pharmacyId).getSingleResult();
        res.setTotalRevenue(revenue);

        res.setAverageOrderValue(totalOrders > 0
                ? revenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);

        res.setTotalReservations((Long) em.createQuery(
                "SELECT COUNT(r) FROM Reservation r WHERE r.pharmacy.id = :pid")
                .setParameter("pid", pharmacyId).getSingleResult());

        res.setCompletedReservations((Long) em.createQuery(
                "SELECT COUNT(r) FROM Reservation r WHERE r.pharmacy.id = :pid AND r.status = 'COMPLETED'")
                .setParameter("pid", pharmacyId).getSingleResult());

        res.setTotalInventoryItems((Long) em.createQuery(
                "SELECT COUNT(i) FROM Inventory i WHERE i.pharmacy.id = :pid")
                .setParameter("pid", pharmacyId).getSingleResult());

        res.setLowStockItems((Long) em.createQuery(
                "SELECT COUNT(i) FROM Inventory i WHERE i.pharmacy.id = :pid AND i.quantity <= i.lowStockThreshold")
                .setParameter("pid", pharmacyId).getSingleResult());

        res.setPendingPurchaseOrders((Long) em.createQuery(
                "SELECT COUNT(po) FROM PurchaseOrder po WHERE po.pharmacy.id = :pid AND po.status IN ('PENDING','APPROVED','SHIPPED')")
                .setParameter("pid", pharmacyId).getSingleResult());

        // ── Monthly trends ──────────────────────────────────────────────────
        LocalDateTime from = LocalDateTime.now().minusMonths(6);
        res.setMonthlyOrderVolume(buildMonthlyCountSeriesScoped(
                "SELECT FUNCTION('MONTH', o.createdAt), FUNCTION('YEAR', o.createdAt), COUNT(o) " +
                "FROM Order o WHERE o.pharmacy.id = :pid AND o.createdAt >= :from " +
                "GROUP BY FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt) " +
                "ORDER BY FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt)", pharmacyId));

        res.setMonthlyRevenue(buildMonthlySumSeriesScoped(
                "SELECT FUNCTION('MONTH', o.createdAt), FUNCTION('YEAR', o.createdAt), COALESCE(SUM(o.totalPrice), 0) " +
                "FROM Order o WHERE o.pharmacy.id = :pid AND o.paymentStatus = 'PAID' AND o.createdAt >= :from " +
                "GROUP BY FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt) " +
                "ORDER BY FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt)", pharmacyId));

        // ── Distributions ───────────────────────────────────────────────────
        res.setOrderStatusDistribution(buildStatusDistributionScoped(
                "SELECT o.status, COUNT(o) FROM Order o WHERE o.pharmacy.id = :pid GROUP BY o.status", pharmacyId));
        res.setReservationStatusDistribution(buildStatusDistributionScoped(
                "SELECT r.status, COUNT(r) FROM Reservation r WHERE r.pharmacy.id = :pid GROUP BY r.status", pharmacyId));
        res.setPaymentMethodDistribution(buildStatusDistributionScoped(
                "SELECT o.paymentMethod, COUNT(o) FROM Order o WHERE o.pharmacy.id = :pid GROUP BY o.paymentMethod", pharmacyId));

        // ── Top selling medicines ───────────────────────────────────────────
        List<Object[]> topMeds = em.createQuery(
                "SELECT m.name, SUM(oi.quantity) as sold FROM OrderItem oi " +
                "JOIN oi.order o JOIN oi.medicine m " +
                "WHERE o.pharmacy.id = :pid AND o.status = 'DELIVERED' " +
                "GROUP BY m.id, m.name ORDER BY sold DESC", Object[].class)
                .setParameter("pid", pharmacyId)
                .setMaxResults(5).getResultList();
        res.setTopSellingMedicines(toNameValueList(topMeds, "medicine", "unitsSold"));

        // ── Low stock alerts ────────────────────────────────────────────────
        List<Object[]> lowStock = em.createQuery(
                "SELECT m.name, i.quantity, i.lowStockThreshold FROM Inventory i JOIN i.medicine m " +
                "WHERE i.pharmacy.id = :pid AND i.quantity <= i.lowStockThreshold ORDER BY i.quantity ASC", Object[].class)
                .setParameter("pid", pharmacyId)
                .setMaxResults(10).getResultList();
        List<Map<String, Object>> lowStockList = new ArrayList<>();
        for (Object[] row : lowStock) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("medicine", row[0]);
            item.put("quantity", row[1]);
            item.put("threshold", row[2]);
            lowStockList.add(item);
        }
        res.setLowStockAlerts(lowStockList);

        return res;
    }

    // ════════════════════════════════════════════════════════════════════════
    // SUPPLIER ANALYTICS
    // ════════════════════════════════════════════════════════════════════════

    @Cacheable(value = "supplierAnalytics", key = "#supplierId")
    public SupplierAnalyticsResponse getSupplierAnalytics(Long supplierId) {
        SupplierAnalyticsResponse res = new SupplierAnalyticsResponse();

        // ── KPIs ────────────────────────────────────────────────────────────
        res.setTotalPurchaseOrders((Long) em.createQuery(
                "SELECT COUNT(po) FROM PurchaseOrder po WHERE po.supplier.id = :sid")
                .setParameter("sid", supplierId).getSingleResult());

        BigDecimal procValue = (BigDecimal) em.createQuery(
                "SELECT COALESCE(SUM(po.totalPrice), 0) FROM PurchaseOrder po WHERE po.supplier.id = :sid AND po.status = 'RECEIVED'")
                .setParameter("sid", supplierId).getSingleResult();
        res.setTotalProcurementValue(procValue);

        res.setPendingOrders((Long) em.createQuery(
                "SELECT COUNT(po) FROM PurchaseOrder po WHERE po.supplier.id = :sid AND po.status = 'PENDING'")
                .setParameter("sid", supplierId).getSingleResult());
        res.setApprovedOrders((Long) em.createQuery(
                "SELECT COUNT(po) FROM PurchaseOrder po WHERE po.supplier.id = :sid AND po.status = 'APPROVED'")
                .setParameter("sid", supplierId).getSingleResult());
        res.setShippedOrders((Long) em.createQuery(
                "SELECT COUNT(po) FROM PurchaseOrder po WHERE po.supplier.id = :sid AND po.status = 'SHIPPED'")
                .setParameter("sid", supplierId).getSingleResult());
        res.setReceivedOrders((Long) em.createQuery(
                "SELECT COUNT(po) FROM PurchaseOrder po WHERE po.supplier.id = :sid AND po.status = 'RECEIVED'")
                .setParameter("sid", supplierId).getSingleResult());
        res.setCancelledOrders((Long) em.createQuery(
                "SELECT COUNT(po) FROM PurchaseOrder po WHERE po.supplier.id = :sid AND po.status = 'CANCELLED'")
                .setParameter("sid", supplierId).getSingleResult());

        res.setTotalProducts((Long) em.createQuery(
                "SELECT COUNT(sp) FROM SupplierProduct sp WHERE sp.supplier.id = :sid")
                .setParameter("sid", supplierId).getSingleResult());

        // ── Monthly trends ──────────────────────────────────────────────────
        res.setMonthlyPurchaseOrderVolume(buildMonthlyCountSeriesScoped(
                "SELECT FUNCTION('MONTH', po.createdAt), FUNCTION('YEAR', po.createdAt), COUNT(po) " +
                "FROM PurchaseOrder po WHERE po.supplier.id = :pid AND po.createdAt >= :from " +
                "GROUP BY FUNCTION('YEAR', po.createdAt), FUNCTION('MONTH', po.createdAt) " +
                "ORDER BY FUNCTION('YEAR', po.createdAt), FUNCTION('MONTH', po.createdAt)", supplierId));

        res.setMonthlyProcurementValue(buildMonthlySumSeriesScoped(
                "SELECT FUNCTION('MONTH', po.createdAt), FUNCTION('YEAR', po.createdAt), COALESCE(SUM(po.totalPrice), 0) " +
                "FROM PurchaseOrder po WHERE po.supplier.id = :pid AND po.status = 'RECEIVED' AND po.createdAt >= :from " +
                "GROUP BY FUNCTION('YEAR', po.createdAt), FUNCTION('MONTH', po.createdAt) " +
                "ORDER BY FUNCTION('YEAR', po.createdAt), FUNCTION('MONTH', po.createdAt)", supplierId));

        // ── Distributions ───────────────────────────────────────────────────
        res.setOrderStatusDistribution(buildStatusDistributionScoped(
                "SELECT po.status, COUNT(po) FROM PurchaseOrder po WHERE po.supplier.id = :pid GROUP BY po.status", supplierId));

        // ── Top pharmacies by procurement ───────────────────────────────────
        List<Object[]> topPharmacies = em.createQuery(
                "SELECT ph.name, COALESCE(SUM(po.totalPrice), 0) as val FROM PurchaseOrder po JOIN po.pharmacy ph " +
                "WHERE po.supplier.id = :sid AND po.status = 'RECEIVED' " +
                "GROUP BY ph.id, ph.name ORDER BY val DESC", Object[].class)
                .setParameter("sid", supplierId)
                .setMaxResults(5).getResultList();
        res.setTopPharmaciesByProcurement(toNameValueList(topPharmacies, "pharmacy", "value"));

        // ── Top products by order frequency ────────────────────────────────
        List<Object[]> topProducts = em.createQuery(
                "SELECT m.name, COUNT(poi) as freq FROM PurchaseOrderItem poi " +
                "JOIN poi.medicine m JOIN poi.purchaseOrder po " +
                "WHERE po.supplier.id = :sid " +
                "GROUP BY m.id, m.name ORDER BY freq DESC", Object[].class)
                .setParameter("sid", supplierId)
                .setMaxResults(5).getResultList();
        res.setTopProductsByOrderFrequency(toNameValueList(topProducts, "product", "orders"));

        return res;
    }

    // ════════════════════════════════════════════════════════════════════════
    // PRIVATE HELPERS
    // ════════════════════════════════════════════════════════════════════════

    private long count(String jpql) {
        return (Long) em.createQuery(jpql).getSingleResult();
    }

    /** Build month-label → count series for the last 6 months (platform-wide) */
    private List<Map<String, Object>> buildMonthlyCountSeries(String jpql) {
        LocalDateTime from = LocalDateTime.now().minusMonths(6);
        List<Object[]> rows = em.createQuery(jpql, Object[].class)
                .setParameter("from", from).getResultList();
        return toMonthSeries(rows, "count");
    }

    /** Build month-label → sum series for the last 6 months (platform-wide) */
    private List<Map<String, Object>> buildMonthlySumSeries(String jpql) {
        LocalDateTime from = LocalDateTime.now().minusMonths(6);
        List<Object[]> rows = em.createQuery(jpql, Object[].class)
                .setParameter("from", from).getResultList();
        return toMonthSeries(rows, "value");
    }

    /** Build month series scoped to a pharmacy/supplier (pid parameter) */
    private List<Map<String, Object>> buildMonthlyCountSeriesScoped(String jpql, Long scopeId) {
        LocalDateTime from = LocalDateTime.now().minusMonths(6);
        List<Object[]> rows = em.createQuery(jpql, Object[].class)
                .setParameter("pid", scopeId)
                .setParameter("from", from).getResultList();
        return toMonthSeries(rows, "count");
    }

    private List<Map<String, Object>> buildMonthlySumSeriesScoped(String jpql, Long scopeId) {
        LocalDateTime from = LocalDateTime.now().minusMonths(6);
        List<Object[]> rows = em.createQuery(jpql, Object[].class)
                .setParameter("pid", scopeId)
                .setParameter("from", from).getResultList();
        return toMonthSeries(rows, "value");
    }

    /** rows[i] = [month(int), year(int), count/sum] → [{month:"Jan 2026", count:N}] */
    private List<Map<String, Object>> toMonthSeries(List<Object[]> rows, String valueKey) {
        String[] monthNames = {"", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                               "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            int month = ((Number) row[0]).intValue();
            int year  = ((Number) row[1]).intValue();
            Object val = row[2];
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("month", monthNames[month] + " " + year);
            point.put(valueKey, val);
            result.add(point);
        }
        return result;
    }

    private List<Map<String, Object>> buildStatusDistribution(String jpql) {
        List<Object[]> rows = em.createQuery(jpql, Object[].class).getResultList();
        return toStatusList(rows);
    }

    private List<Map<String, Object>> buildStatusDistributionScoped(String jpql, Long scopeId) {
        List<Object[]> rows = em.createQuery(jpql, Object[].class)
                .setParameter("pid", scopeId).getResultList();
        return toStatusList(rows);
    }

    private List<Map<String, Object>> toStatusList(List<Object[]> rows) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("status", row[0]);
            item.put("count", row[1]);
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> toNameValueList(List<Object[]> rows, String nameKey, String valueKey) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put(nameKey, row[0]);
            item.put(valueKey, row[1]);
            result.add(item);
        }
        return result;
    }

    @Scheduled(fixedRate = 300000) // 5 minutes (300,000 ms)
    @CacheEvict(value = {"adminAnalytics", "ownerAnalytics", "supplierAnalytics"}, allEntries = true)
    public void evictAnalyticsCache() {
        // Evicts analytics caches automatically every 5 minutes
    }
}
