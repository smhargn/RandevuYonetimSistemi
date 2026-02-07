package business.appointment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {
    private LocalDate date;
    private Boolean isAvailable;
    private Boolean isHoliday;
    private String holidayName;
    private List<TimeSlotAvailability> availableSlots;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSlotAvailability {
        private LocalTime startTime;
        private LocalTime endTime;
        private Boolean isAvailable;
        private Integer capacity;
        private Integer bookedCount;
        private List<Long> availableEmployeeIds;
    }
}
