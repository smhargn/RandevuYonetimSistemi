package business.appointment.dto.response;

import business.appointment.entity.TimeSlotOverride;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSlotOverrideResponse {
    private Long id;
    private Long businessId;
    private Long employeeId;
    private String employeeName;
    private LocalDate overrideDate;
    private TimeSlotOverride.OverrideType overrideType;
    private LocalTime startTime;
    private LocalTime endTime;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
