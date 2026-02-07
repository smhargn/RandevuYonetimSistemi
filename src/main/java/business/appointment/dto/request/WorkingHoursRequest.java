package business.appointment.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkingHoursRequest {

    private Long employeeId;

    private DayOfWeek dayOfWeek;

    private Boolean isWorkingDay;

    private LocalTime startTime;

    private LocalTime endTime;

    private List<BreakTimeRequest> breaks;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BreakTimeRequest {
        private String name;
        private LocalTime startTime;
        private LocalTime endTime;
    }
}
