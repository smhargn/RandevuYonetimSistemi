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
public class ServicePopularityResponse {
    private LocalDate startDate;
    private LocalDate endDate;

    private Integer totalAppointments;
    private List<ServiceStats> services;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceStats {
        private Long serviceId;
        private String serviceName;
        private String categoryName;
        private Integer appointmentCount;
        private Double percentage;
        private BigDecimal totalRevenue;
        private Integer uniqueCustomers;
        private Double averageRating; // For future use
    }
}
