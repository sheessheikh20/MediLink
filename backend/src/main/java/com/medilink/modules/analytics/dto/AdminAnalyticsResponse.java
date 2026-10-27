package com.medilink.modules.analytics.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Top-level response payload for the Admin Analytics dashboard.
 * All numeric aggregations are computed server-side via JPQL.
 */
public class AdminAnalyticsResponse {

    // ── Platform-wide KPIs ──────────────────────────────────────────────────
    private long totalUsers;
    private long totalPharmacies;
    private long verifiedPharmacies;
    private long totalOrders;
    private BigDecimal totalRevenue;
    private long totalPrescriptions;
    private long totalAppointments;
    private long totalLabBookings;

    // ── Monthly growth (last 6 months) ─────────────────────────────────────
    /** e.g. [{month:"Jan 2026", count:42}, ...] */
    private List<Map<String, Object>> monthlyUserGrowth;
    private List<Map<String, Object>> monthlyOrderVolume;
    private List<Map<String, Object>> monthlyRevenue;

    // ── Distribution breakdowns ─────────────────────────────────────────────
    /** Order status distribution */
    private List<Map<String, Object>> orderStatusDistribution;
    /** Payment method breakdown */
    private List<Map<String, Object>> paymentMethodDistribution;
    /** Prescription status breakdown */
    private List<Map<String, Object>> prescriptionStatusDistribution;
    /** Appointment status breakdown */
    private List<Map<String, Object>> appointmentStatusDistribution;
    /** Lab booking status breakdown */
    private List<Map<String, Object>> labBookingStatusDistribution;

    // ── Leaderboards ───────────────────────────────────────────────────────
    /** Top 5 pharmacies by order volume */
    private List<Map<String, Object>> topPharmaciesByOrders;
    /** Top 5 medicines by inventory stock */
    private List<Map<String, Object>> topMedicinesByStock;

    public AdminAnalyticsResponse() {}

    // Getters & Setters
    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getTotalPharmacies() { return totalPharmacies; }
    public void setTotalPharmacies(long totalPharmacies) { this.totalPharmacies = totalPharmacies; }

    public long getVerifiedPharmacies() { return verifiedPharmacies; }
    public void setVerifiedPharmacies(long verifiedPharmacies) { this.verifiedPharmacies = verifiedPharmacies; }

    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public long getTotalPrescriptions() { return totalPrescriptions; }
    public void setTotalPrescriptions(long totalPrescriptions) { this.totalPrescriptions = totalPrescriptions; }

    public long getTotalAppointments() { return totalAppointments; }
    public void setTotalAppointments(long totalAppointments) { this.totalAppointments = totalAppointments; }

    public long getTotalLabBookings() { return totalLabBookings; }
    public void setTotalLabBookings(long totalLabBookings) { this.totalLabBookings = totalLabBookings; }

    public List<Map<String, Object>> getMonthlyUserGrowth() { return monthlyUserGrowth; }
    public void setMonthlyUserGrowth(List<Map<String, Object>> monthlyUserGrowth) { this.monthlyUserGrowth = monthlyUserGrowth; }

    public List<Map<String, Object>> getMonthlyOrderVolume() { return monthlyOrderVolume; }
    public void setMonthlyOrderVolume(List<Map<String, Object>> monthlyOrderVolume) { this.monthlyOrderVolume = monthlyOrderVolume; }

    public List<Map<String, Object>> getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(List<Map<String, Object>> monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }

    public List<Map<String, Object>> getOrderStatusDistribution() { return orderStatusDistribution; }
    public void setOrderStatusDistribution(List<Map<String, Object>> orderStatusDistribution) { this.orderStatusDistribution = orderStatusDistribution; }

    public List<Map<String, Object>> getPaymentMethodDistribution() { return paymentMethodDistribution; }
    public void setPaymentMethodDistribution(List<Map<String, Object>> paymentMethodDistribution) { this.paymentMethodDistribution = paymentMethodDistribution; }

    public List<Map<String, Object>> getPrescriptionStatusDistribution() { return prescriptionStatusDistribution; }
    public void setPrescriptionStatusDistribution(List<Map<String, Object>> prescriptionStatusDistribution) { this.prescriptionStatusDistribution = prescriptionStatusDistribution; }

    public List<Map<String, Object>> getAppointmentStatusDistribution() { return appointmentStatusDistribution; }
    public void setAppointmentStatusDistribution(List<Map<String, Object>> appointmentStatusDistribution) { this.appointmentStatusDistribution = appointmentStatusDistribution; }

    public List<Map<String, Object>> getLabBookingStatusDistribution() { return labBookingStatusDistribution; }
    public void setLabBookingStatusDistribution(List<Map<String, Object>> labBookingStatusDistribution) { this.labBookingStatusDistribution = labBookingStatusDistribution; }

    public List<Map<String, Object>> getTopPharmaciesByOrders() { return topPharmaciesByOrders; }
    public void setTopPharmaciesByOrders(List<Map<String, Object>> topPharmaciesByOrders) { this.topPharmaciesByOrders = topPharmaciesByOrders; }

    public List<Map<String, Object>> getTopMedicinesByStock() { return topMedicinesByStock; }
    public void setTopMedicinesByStock(List<Map<String, Object>> topMedicinesByStock) { this.topMedicinesByStock = topMedicinesByStock; }
}
