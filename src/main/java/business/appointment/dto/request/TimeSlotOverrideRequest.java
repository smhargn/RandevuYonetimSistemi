package business.appointment.dto.request;

import business.appointment.entity.TimeSlotOverride;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSlotOverrideRequest {

    private Long employeeId;

    @NotNull(message = "Date is required")
    private LocalDate overrideDate;

    @NotNull(message = "Override type is required")
    private TimeSlotOverride.OverrideType overrideType;

    private LocalTime startTime;

    private LocalTime endTime;

    private String reason;
}
