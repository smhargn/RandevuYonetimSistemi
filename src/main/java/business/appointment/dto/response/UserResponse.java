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
public class UserResponse {
    private Long id;
    private String name;
    private String phoneNumber;
    private String email;
    private String businessCode;
    private String businessName;
    private LocalDateTime createdAt;
    private LocalDate birthday;
    private String preferredContactMethod;
}
