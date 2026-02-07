package business.appointment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDetailResponse {
    private Long id;
    private String name;
    private String phoneNumber;
    private String email;
    private LocalDate birthday;
    private String preferredContactMethod;
    private LocalDateTime createdAt;

    // Statistics
    private Integer totalAppointments;
    private Integer completedAppointments;
    private Integer cancelledAppointments;
    private LocalDateTime lastVisit;

    // Related data
    private List<CustomerTagResponse> tags;
    private List<CustomerNoteResponse> recentNotes;
}
