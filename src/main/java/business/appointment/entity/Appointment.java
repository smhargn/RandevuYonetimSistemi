package business.appointment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointment")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Business ID is required")
    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @NotNull(message = "User ID is required")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull(message = "Time slot ID is required")
    @Column(name = "time_slot_id", nullable = false)
    private Long timeSlotId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AppointmentStatus status = AppointmentStatus.PENDING;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "employee_id")
    private Long employeeId;

    @Column(name = "branch_id")
    private Long branchId;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted", nullable = false)
    @Builder.Default
    private Boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Transient
    private String userName;

    @Transient
    private String userPhoneNumber;

    @Transient
    private String businessName;

    @Transient
    private LocalDate slotDate;

    @Transient
    private String slotStartTime;

    @Transient
    private String slotEndTime;

    @Transient
    private String serviceName;

    @Transient
    private Integer serviceDuration;

    @Transient
    private BigDecimal servicePrice;

    @Transient
    private String employeeName;

    public enum AppointmentStatus {
        PENDING,
        CONFIRMED,
        CANCELLED
    }
}
