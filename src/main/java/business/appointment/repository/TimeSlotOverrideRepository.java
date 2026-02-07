package business.appointment.repository;

import business.appointment.entity.TimeSlotOverride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimeSlotOverrideRepository extends JpaRepository<TimeSlotOverride, Long> {

    @Query("SELECT t FROM TimeSlotOverride t WHERE t.businessId = :businessId AND t.employeeId IS NULL AND t.deleted = false ORDER BY t.overrideDate")
    List<TimeSlotOverride> findBusinessOverrides(@Param("businessId") Long businessId);

    @Query("SELECT t FROM TimeSlotOverride t WHERE t.businessId = :businessId AND t.employeeId IS NULL AND t.overrideDate = :date AND t.deleted = false")
    Optional<TimeSlotOverride> findBusinessOverrideByDate(@Param("businessId") Long businessId, @Param("date") LocalDate date);

    @Query("SELECT t FROM TimeSlotOverride t WHERE t.businessId = :businessId AND t.employeeId = :employeeId AND t.overrideDate = :date AND t.deleted = false")
    Optional<TimeSlotOverride> findEmployeeOverrideByDate(@Param("businessId") Long businessId, @Param("employeeId") Long employeeId, @Param("date") LocalDate date);

    @Query("SELECT t FROM TimeSlotOverride t WHERE t.businessId = :businessId AND t.employeeId IS NULL AND t.overrideDate BETWEEN :startDate AND :endDate AND t.deleted = false ORDER BY t.overrideDate")
    List<TimeSlotOverride> findBusinessOverridesInRange(@Param("businessId") Long businessId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT t FROM TimeSlotOverride t WHERE t.id = :id AND t.businessId = :businessId AND t.deleted = false")
    Optional<TimeSlotOverride> findByIdAndBusinessId(@Param("id") Long id, @Param("businessId") Long businessId);
}
