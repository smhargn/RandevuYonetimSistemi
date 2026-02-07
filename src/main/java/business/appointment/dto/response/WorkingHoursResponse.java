package business.appointment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkingHoursResponse {
    private Long id;
    private Long businessId;
    private Long employeeId;
    private DayOfWeek dayOfWeek;
    private String dayName;
    private Boolean isWorkingDay;
    private LocalTime startTime;
    private LocalTime endTime;
    private List<BreakTimeResponse> breaks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BreakTimeResponse {
        private Long id;
        private String name;
        private LocalTime startTime;
        private LocalTime endTime;
    }
}
