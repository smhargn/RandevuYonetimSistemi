package business.appointment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueReportResponse {
    private LocalDate startDate;
    private LocalDate endDate;

    private BigDecimal totalRevenue;
    private BigDecimal averageDaily;
    private BigDecimal highestDaily;
    private LocalDate highestDailyDate;

    private List<DailyRevenue> dailyBreakdown;
    private List<ServiceRevenue> byService;
    private List<EmployeeRevenue> byEmployee;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyRevenue {
        private LocalDate date;
        private BigDecimal revenue;
        private Integer appointmentCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceRevenue {
        private Long serviceId;
        private String serviceName;
        private BigDecimal revenue;
        private Integer appointmentCount;
        private Double percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmployeeRevenue {
        private Long employeeId;
        private String employeeName;
        private BigDecimal revenue;
        private Integer appointmentCount;
        private Double percentage;
    }
}
