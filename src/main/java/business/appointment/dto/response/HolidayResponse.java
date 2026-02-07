package business.appointment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HolidayResponse {
    private Long id;
    private Long businessId;
    private Long employeeId;
    private String employeeName;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isRecurring;
    private String description;
    private Integer totalDays;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
