package business.appointment.repository;

import business.appointment.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("SELECT a FROM Appointment a WHERE a.userId = :userId AND a.deleted = false ORDER BY a.createdAt DESC")
    List<Appointment> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    @Query("SELECT a FROM Appointment a WHERE a.userId = :userId AND a.deleted = false")
    Page<Appointment> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE a.businessId = :businessId AND a.deleted = false ORDER BY a.createdAt DESC")
    List<Appointment> findByBusinessIdOrderByCreatedAtDesc(@Param("businessId") Long businessId);

    @Query("SELECT a FROM Appointment a WHERE a.businessId = :businessId AND a.deleted = false")
    Page<Appointment> findByBusinessId(@Param("businessId") Long businessId, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE a.businessId = :businessId AND a.status = :status AND a.deleted = false ORDER BY a.createdAt DESC")
    List<Appointment> findByBusinessIdAndStatusOrderByCreatedAtDesc(@Param("businessId") Long businessId, @Param("status") Appointment.AppointmentStatus status);

    @Query("SELECT a FROM Appointment a WHERE a.userId = :userId AND a.timeSlotId = :timeSlotId AND a.deleted = false")
    Optional<Appointment> findByUserIdAndTimeSlotId(@Param("userId") Long userId, @Param("timeSlotId") Long timeSlotId);

    @Query("SELECT a FROM Appointment a WHERE a.timeSlotId = :timeSlotId AND a.status != 'CANCELLED' AND a.deleted = false")
    List<Appointment> findActiveAppointmentsByTimeSlotId(@Param("timeSlotId") Long timeSlotId);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.timeSlotId = :timeSlotId AND a.status != 'CANCELLED' AND a.deleted = false")
    Integer countActiveAppointmentsByTimeSlotId(@Param("timeSlotId") Long timeSlotId);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Appointment a WHERE a.userId = :userId AND a.timeSlotId = :timeSlotId AND a.status != :status AND a.deleted = false")
    boolean existsByUserIdAndTimeSlotIdAndStatusNot(@Param("userId") Long userId, @Param("timeSlotId") Long timeSlotId, @Param("status") Appointment.AppointmentStatus status);

    // CRM related queries
    @Query("SELECT DISTINCT a.userId FROM Appointment a WHERE a.businessId = :businessId AND a.deleted = false")
    List<Long> findDistinctUserIdsByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT a FROM Appointment a WHERE a.businessId = :businessId AND a.userId = :userId AND a.deleted = false ORDER BY a.createdAt DESC")
    List<Appointment> findByBusinessIdAndUserIdOrderByCreatedAtDesc(@Param("businessId") Long businessId, @Param("userId") Long userId);

    @Query("SELECT a FROM Appointment a WHERE a.businessId = :businessId AND a.userId = :userId AND a.deleted = false")
    Page<Appointment> findByBusinessIdAndUserId(@Param("businessId") Long businessId, @Param("userId") Long userId, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.businessId = :businessId AND a.userId = :userId AND a.deleted = false")
    Integer countByBusinessIdAndUserId(@Param("businessId") Long businessId, @Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.businessId = :businessId AND a.userId = :userId AND a.status = :status AND a.deleted = false")
    Integer countByBusinessIdAndUserIdAndStatus(@Param("businessId") Long businessId, @Param("userId") Long userId, @Param("status") Appointment.AppointmentStatus status);

    @Query("SELECT a FROM Appointment a WHERE a.businessId = :businessId AND a.userId = :userId AND a.status = 'CONFIRMED' AND a.deleted = false ORDER BY a.createdAt DESC")
    List<Appointment> findLastCompletedByBusinessIdAndUserId(@Param("businessId") Long businessId, @Param("userId") Long userId, Pageable pageable);

    // Report queries
    @Query("SELECT a FROM Appointment a WHERE a.businessId = :businessId AND a.createdAt >= :startDate AND a.createdAt < :endDate AND a.deleted = false")
    List<Appointment> findByBusinessIdAndDateRange(@Param("businessId") Long businessId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.businessId = :businessId AND a.createdAt >= :startDate AND a.createdAt < :endDate AND a.deleted = false")
    Integer countByBusinessIdAndDateRange(@Param("businessId") Long businessId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.businessId = :businessId AND a.status = :status AND a.createdAt >= :startDate AND a.createdAt < :endDate AND a.deleted = false")
    Integer countByBusinessIdAndStatusAndDateRange(@Param("businessId") Long businessId, @Param("status") Appointment.AppointmentStatus status, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(DISTINCT a.userId) FROM Appointment a WHERE a.businessId = :businessId AND a.createdAt >= :startDate AND a.createdAt < :endDate AND a.deleted = false")
    Integer countDistinctUsersByBusinessIdAndDateRange(@Param("businessId") Long businessId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(DISTINCT a.userId) FROM Appointment a WHERE a.businessId = :businessId AND a.deleted = false AND a.userId NOT IN (SELECT DISTINCT a2.userId FROM Appointment a2 WHERE a2.businessId = :businessId AND a2.createdAt < :startDate AND a2.deleted = false)")
    Integer countNewUsersByBusinessIdAndDateRange(@Param("businessId") Long businessId, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT a.serviceId, COUNT(a) FROM Appointment a WHERE a.businessId = :businessId AND a.serviceId IS NOT NULL AND a.createdAt >= :startDate AND a.createdAt < :endDate AND a.deleted = false GROUP BY a.serviceId ORDER BY COUNT(a) DESC")
    List<Object[]> countByServiceAndDateRange(@Param("businessId") Long businessId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a.employeeId, COUNT(a) FROM Appointment a WHERE a.businessId = :businessId AND a.employeeId IS NOT NULL AND a.createdAt >= :startDate AND a.createdAt < :endDate AND a.deleted = false GROUP BY a.employeeId ORDER BY COUNT(a) DESC")
    List<Object[]> countByEmployeeAndDateRange(@Param("businessId") Long businessId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a.employeeId, a.status, COUNT(a) FROM Appointment a WHERE a.businessId = :businessId AND a.employeeId IS NOT NULL AND a.createdAt >= :startDate AND a.createdAt < :endDate AND a.deleted = false GROUP BY a.employeeId, a.status")
    List<Object[]> countByEmployeeAndStatusAndDateRange(@Param("businessId") Long businessId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.businessId = :businessId AND a.deleted = false")
    Integer countByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.businessId = :businessId AND a.status = :status AND a.deleted = false")
    Integer countByBusinessIdAndStatus(@Param("businessId") Long businessId, @Param("status") Appointment.AppointmentStatus status);
}
