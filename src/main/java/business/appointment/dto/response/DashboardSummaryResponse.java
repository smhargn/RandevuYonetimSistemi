package business.appointment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {
    private String period; // DAILY, WEEKLY, MONTHLY

    // Appointment Statistics
    private Integer totalAppointments;
    private Integer pendingAppointments;
    private Integer confirmedAppointments;
    private Integer cancelledAppointments;

    // Customer Statistics
    private Integer totalCustomers;
    private Integer newCustomers;
    private Integer returningCustomers;

    // Revenue (if service prices are available)
    private BigDecimal totalRevenue;
    private BigDecimal averageRevenuePerAppointment;

    // Employee Statistics
    private Integer totalEmployees;
    private Integer activeEmployees;

    // Service Statistics
    private Integer totalServices;
    private String mostPopularService;
    private Integer mostPopularServiceCount;

    // Trends (comparison with previous period)
    private Double appointmentGrowthRate;
    private Double revenueGrowthRate;
    private Double customerGrowthRate;

    // Today's appointments
    private Integer todayAppointments;
    private Integer upcomingAppointments;
}
