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
public class CalendarDayResponse {
    private LocalDate date;
    private String dayOfWeek;
    private Boolean isWorkingDay;
    private Boolean isHoliday;
    private String holidayName;
    private Boolean hasOverride;
    private LocalTime workingStartTime;
    private LocalTime workingEndTime;
    private Integer totalAppointments;
    private Integer pendingAppointments;
    private Integer confirmedAppointments;
    private List<AppointmentSummary> appointments;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AppointmentSummary {
        private Long id;
        private LocalTime startTime;
        private LocalTime endTime;
        private String customerName;
        private String serviceName;
        private String employeeName;
        private String status;
    }
}
