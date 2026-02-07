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
public class OccupancyResponse {
    private LocalDate startDate;
    private LocalDate endDate;

    private Double averageOccupancyRate;
    private Double peakOccupancyRate;
    private String peakDay; // e.g., "SATURDAY"
    private String peakHour; // e.g., "14:00"

    private List<DailyOccupancy> dailyOccupancy;
    private Map<String, Double> dayOfWeekAverage; // MONDAY -> 75.5%
    private Map<String, Double> hourlyAverage; // "09:00" -> 60.0%

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyOccupancy {
        private LocalDate date;
        private Integer totalSlots;
        private Integer bookedSlots;
        private Double occupancyRate;
    }
}
