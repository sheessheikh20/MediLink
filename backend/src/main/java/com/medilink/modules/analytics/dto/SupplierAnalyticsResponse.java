package com.medilink.modules.analytics.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Analytics payload for a Supplier dashboard.
 * Scoped to a single supplier identified by the authenticated user.
 */
public class SupplierAnalyticsResponse {

    // ── Supplier-scoped KPIs ────────────────────────────────────────────────
    private long totalPurchaseOrders;
    private BigDecimal totalProcurementValue;
    private long pendingOrders;
    private long approvedOrders;
    private long shippedOrders;
    private long receivedOrders;
    private long cancelledOrders;
    private long totalProducts;

    // ── Monthly purchase order volume ───────────────────────────────────────
    private List<Map<String, Object>> monthlyPurchaseOrderVolume;
    private List<Map<String, Object>> monthlyProcurementValue;

    // ── Distributions ───────────────────────────────────────────────────────
    private List<Map<String, Object>> orderStatusDistribution;
    /** Top 5 pharmacies by procurement value */
    private List<Map<String, Object>> topPharmaciesByProcurement;
    /** Top 5 products by order frequency */
    private List<Map<String, Object>> topProductsByOrderFrequency;

    public SupplierAnalyticsResponse() {}

    public long getTotalPurchaseOrders() { return totalPurchaseOrders; }
    public void setTotalPurchaseOrders(long totalPurchaseOrders) { this.totalPurchaseOrders = totalPurchaseOrders; }

    public BigDecimal getTotalProcurementValue() { return totalProcurementValue; }
    public void setTotalProcurementValue(BigDecimal totalProcurementValue) { this.totalProcurementValue = totalProcurementValue; }

    public long getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(long pendingOrders) { this.pendingOrders = pendingOrders; }

    public long getApprovedOrders() { return approvedOrders; }
    public void setApprovedOrders(long approvedOrders) { this.approvedOrders = approvedOrders; }

    public long getShippedOrders() { return shippedOrders; }
    public void setShippedOrders(long shippedOrders) { this.shippedOrders = shippedOrders; }

    public long getReceivedOrders() { return receivedOrders; }
    public void setReceivedOrders(long receivedOrders) { this.receivedOrders = receivedOrders; }

    public long getCancelledOrders() { return cancelledOrders; }
    public void setCancelledOrders(long cancelledOrders) { this.cancelledOrders = cancelledOrders; }

    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }

    public List<Map<String, Object>> getMonthlyPurchaseOrderVolume() { return monthlyPurchaseOrderVolume; }
    public void setMonthlyPurchaseOrderVolume(List<Map<String, Object>> monthlyPurchaseOrderVolume) { this.monthlyPurchaseOrderVolume = monthlyPurchaseOrderVolume; }

    public List<Map<String, Object>> getMonthlyProcurementValue() { return monthlyProcurementValue; }
    public void setMonthlyProcurementValue(List<Map<String, Object>> monthlyProcurementValue) { this.monthlyProcurementValue = monthlyProcurementValue; }

    public List<Map<String, Object>> getOrderStatusDistribution() { return orderStatusDistribution; }
    public void setOrderStatusDistribution(List<Map<String, Object>> orderStatusDistribution) { this.orderStatusDistribution = orderStatusDistribution; }

    public List<Map<String, Object>> getTopPharmaciesByProcurement() { return topPharmaciesByProcurement; }
    public void setTopPharmaciesByProcurement(List<Map<String, Object>> topPharmaciesByProcurement) { this.topPharmaciesByProcurement = topPharmaciesByProcurement; }

    public List<Map<String, Object>> getTopProductsByOrderFrequency() { return topProductsByOrderFrequency; }
    public void setTopProductsByOrderFrequency(List<Map<String, Object>> topProductsByOrderFrequency) { this.topProductsByOrderFrequency = topProductsByOrderFrequency; }
}
