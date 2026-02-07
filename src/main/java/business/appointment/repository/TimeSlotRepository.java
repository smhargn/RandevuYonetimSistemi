package business.appointment.repository;

import business.appointment.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    @Query("SELECT t FROM TimeSlot t WHERE t.businessId = :businessId AND t.isActive = true AND t.deleted = false ORDER BY t.date ASC, t.startTime ASC")
    List<TimeSlot> findByBusinessIdAndIsActiveTrueOrderByDateAscStartTimeAsc(@Param("businessId") Long businessId);

    @Query("SELECT t FROM TimeSlot t WHERE t.businessId = :businessId AND t.date > :date AND t.isActive = true AND t.deleted = false ORDER BY t.date ASC, t.startTime ASC")
    List<TimeSlot> findByBusinessIdAndDateAfterAndIsActiveTrueOrderByDateAscStartTimeAsc(@Param("businessId") Long businessId, @Param("date") LocalDate date);

    @Query("SELECT t FROM TimeSlot t WHERE t.businessId = :businessId AND t.date = :date AND t.isActive = true AND t.deleted = false ORDER BY t.startTime ASC")
    List<TimeSlot> findByBusinessIdAndDateAndIsActiveTrue(@Param("businessId") Long businessId, @Param("date") LocalDate date);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.timeSlotId = :timeSlotId AND a.status != 'CANCELLED' AND a.deleted = false")
    Integer countBookedAppointmentsByTimeSlotId(@Param("timeSlotId") Long timeSlotId);
}
