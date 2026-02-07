package business.appointment.dto.response;

import business.appointment.entity.Appointment;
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
public class AppointmentResponse {
    private Long id;
    private Long businessId;
    private String businessName;
    private Long userId;
    private String userName;
    private String userPhoneNumber;
    private Long timeSlotId;
    private LocalDate slotDate;
    private String slotStartTime;
    private String slotEndTime;
    private Appointment.AppointmentStatus status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
