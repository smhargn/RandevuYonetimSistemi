package business.appointment.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCreateRequest {

    private Long categoryId;

    @NotBlank(message = "Service name is required")
    @Size(min = 2, max = 150, message = "Service name must be between 2 and 150 characters")
    private String name;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @NotNull(message = "Duration is required")
    @Min(value = 5, message = "Duration must be at least 5 minutes")
    @Max(value = 480, message = "Duration cannot exceed 480 minutes (8 hours)")
    private Integer duration;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.00", message = "Price must be at least 0")
    private BigDecimal price;

    private Integer displayOrder;

    private Boolean isActive;
}
