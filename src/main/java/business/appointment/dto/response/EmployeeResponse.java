package business.appointment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {
    private Long id;
    private Long businessId;
    private String name;
    private String email;
    private String phone;
    private String title;
    private String bio;
    private String profileImageUrl;
    private Integer displayOrder;
    private Boolean isActive;
    private List<Long> serviceIds;
    private List<String> serviceNames;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
