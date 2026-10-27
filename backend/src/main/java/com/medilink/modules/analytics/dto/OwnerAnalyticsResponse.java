package com.medilink.modules.analytics.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Analytics payload for a Pharmacy Owner dashboard.
 * Scoped to a single pharmacy identified by the authenticated owner.
 */
public class OwnerAnalyticsResponse {

    // ── Pharmacy-scoped KPIs ────────────────────────────────────────────────
    private long totalOrders;
    private BigDecimal totalRevenue;
    private BigDecimal averageOrderValue;
    private long totalReservations;
    private long completedReservations;
    private long lowStockItems;
    private long totalInventoryItems;
    private long pendingPurchaseOrders;

    // ── Monthly trends ──────────────────────────────────────────────────────
    private List<Map<String, Object>> monthlyOrderVolume;
    private List<Map<String, Object>> monthlyRevenue;

    // ── Distributions ───────────────────────────────────────────────────────
    private List<Map<String, Object>> orderStatusDistribution;
    private List<Map<String, Object>> reservationStatusDistribution;
    private List<Map<String, Object>> paymentMethodDistribution;

    // ── Top performers ──────────────────────────────────────────────────────
    /** Top 5 medicines by quantity sold (order items count) */
    private List<Map<String, Object>> topSellingMedicines;
    /** Low stock items (quantity <= threshold) */
    private List<Map<String, Object>> lowStockAlerts;

    public OwnerAnalyticsResponse() {}

    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getAverageOrderValue() { return averageOrderValue; }
    public void setAverageOrderValue(BigDecimal averageOrderValue) { this.averageOrderValue = averageOrderValue; }

    public long getTotalReservations() { return totalReservations; }
    public void setTotalReservations(long totalReservations) { this.totalReservations = totalReservations; }

    public long getCompletedReservations() { return completedReservations; }
    public void setCompletedReservations(long completedReservations) { this.completedReservations = completedReservations; }

    public long getLowStockItems() { return lowStockItems; }
    public void setLowStockItems(long lowStockItems) { this.lowStockItems = lowStockItems; }

    public long getTotalInventoryItems() { return totalInventoryItems; }
    public void setTotalInventoryItems(long totalInventoryItems) { this.totalInventoryItems = totalInventoryItems; }

    public long getPendingPurchaseOrders() { return pendingPurchaseOrders; }
    public void setPendingPurchaseOrders(long pendingPurchaseOrders) { this.pendingPurchaseOrders = pendingPurchaseOrders; }

    public List<Map<String, Object>> getMonthlyOrderVolume() { return monthlyOrderVolume; }
    public void setMonthlyOrderVolume(List<Map<String, Object>> monthlyOrderVolume) { this.monthlyOrderVolume = monthlyOrderVolume; }

    public List<Map<String, Object>> getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(List<Map<String, Object>> monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }

    public List<Map<String, Object>> getOrderStatusDistribution() { return orderStatusDistribution; }
    public void setOrderStatusDistribution(List<Map<String, Object>> orderStatusDistribution) { this.orderStatusDistribution = orderStatusDistribution; }

    public List<Map<String, Object>> getReservationStatusDistribution() { return reservationStatusDistribution; }
    public void setReservationStatusDistribution(List<Map<String, Object>> reservationStatusDistribution) { this.reservationStatusDistribution = reservationStatusDistribution; }

    public List<Map<String, Object>> getPaymentMethodDistribution() { return paymentMethodDistribution; }
    public void setPaymentMethodDistribution(List<Map<String, Object>> paymentMethodDistribution) { this.paymentMethodDistribution = paymentMethodDistribution; }

    public List<Map<String, Object>> getTopSellingMedicines() { return topSellingMedicines; }
    public void setTopSellingMedicines(List<Map<String, Object>> topSellingMedicines) { this.topSellingMedicines = topSellingMedicines; }

    public List<Map<String, Object>> getLowStockAlerts() { return lowStockAlerts; }
    public void setLowStockAlerts(List<Map<String, Object>> lowStockAlerts) { this.lowStockAlerts = lowStockAlerts; }
}
