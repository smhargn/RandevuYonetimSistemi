package business.appointment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentReportResponse {
    private LocalDate startDate;
    private LocalDate endDate;

    // Summary
    private Integer totalAppointments;
    private Integer pendingCount;
    private Integer confirmedCount;
    private Integer cancelledCount;

    // Rates
    private Double confirmationRate;
    private Double cancellationRate;

    // Daily breakdown
    private List<DailyAppointments> dailyBreakdown;

    // By status
    private Map<String, Integer> byStatus;

    // By day of week
    private Map<String, Integer> byDayOfWeek;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyAppointments {
        private LocalDate date;
        private Integer total;
        private Integer pending;
        private Integer confirmed;
        private Integer cancelled;
    }
}
