package business.appointment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentBookRequest {

    @NotBlank(message = "Business code is required")
    private String businessCode;

    @NotNull(message = "Time slot ID is required")
    private Long timeSlotId;

    private String notes;
}
