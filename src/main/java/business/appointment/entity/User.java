package business.appointment.entity;

import business.appointment.dto.response.UserResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_user")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private String email;

    @Column
    private String name;

    @Column(name = "phone_number", nullable = false, unique = true)
    private String phoneNumber;

    @UpdateTimestamp
    @Column(name = "upd_ts", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted", nullable = false)
    @Builder.Default
    private Boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "preferred_contact_method")
    private String preferredContactMethod; // SMS, EMAIL, PHONE

    // Transient fields for API responses
    @Transient
    private String businessCode;

    @Transient
    private String businessName;

    public UserResponse toResponse() {
        return UserResponse.builder()
                .id(id)
                .name(name)
                .phoneNumber(phoneNumber)
                .email(email)
                .businessCode(businessCode)
                .businessName(businessName)
                .createdAt(createdAt)
                .birthday(birthday)
                .preferredContactMethod(preferredContactMethod)
                .build();
    }
}
