package business.appointment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerNoteRequest {

    @NotBlank(message = "Note content is required")
    @Size(max = 2000, message = "Note content must be at most 2000 characters")
    private String content;
}
