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
public class EmployeePerformanceResponse {
    private LocalDate startDate;
    private LocalDate endDate;

    private Integer totalAppointments;
    private List<EmployeeStats> employees;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmployeeStats {
        private Long employeeId;
        private String employeeName;
        private Integer appointmentCount;
        private Integer completedCount;
        private Integer cancelledCount;
        private Double completionRate;
        private BigDecimal totalRevenue;
        private Integer uniqueCustomers;
        private List<String> topServices; // Most performed services
    }
}
