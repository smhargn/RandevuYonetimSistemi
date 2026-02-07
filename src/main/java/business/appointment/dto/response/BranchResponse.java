package business.appointment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchResponse {
    private Long id;
    private Long businessId;
    private String name;
    private String branchCode;
    private String address;
    private String phone;
    private String email;
    private String description;
    private Double latitude;
    private Double longitude;
    private Boolean isMain;
    private Boolean isActive;
    private Integer displayOrder;
    private LocalDateTime createdAt;

    // Statistics
    private Integer employeeCount;
    private Integer serviceCount;

    // Related info
    private String businessName;
}
