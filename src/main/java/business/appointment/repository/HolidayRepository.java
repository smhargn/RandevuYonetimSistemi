package business.appointment.repository;

import business.appointment.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    @Query("SELECT h FROM Holiday h WHERE h.businessId = :businessId AND h.employeeId IS NULL AND h.deleted = false ORDER BY h.startDate")
    List<Holiday> findBusinessHolidays(@Param("businessId") Long businessId);

    @Query("SELECT h FROM Holiday h WHERE h.businessId = :businessId AND h.employeeId = :employeeId AND h.deleted = false ORDER BY h.startDate")
    List<Holiday> findEmployeeHolidays(@Param("businessId") Long businessId, @Param("employeeId") Long employeeId);

    @Query("SELECT h FROM Holiday h WHERE h.businessId = :businessId AND h.employeeId IS NULL AND h.deleted = false AND " +
           "((h.startDate <= :endDate AND h.endDate >= :startDate) OR h.isRecurring = true) ORDER BY h.startDate")
    List<Holiday> findBusinessHolidaysInRange(@Param("businessId") Long businessId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT h FROM Holiday h WHERE h.businessId = :businessId AND (h.employeeId IS NULL OR h.employeeId = :employeeId) AND h.deleted = false AND " +
           "((h.startDate <= :endDate AND h.endDate >= :startDate) OR h.isRecurring = true) ORDER BY h.startDate")
    List<Holiday> findHolidaysForEmployeeInRange(@Param("businessId") Long businessId, @Param("employeeId") Long employeeId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT h FROM Holiday h WHERE h.id = :id AND h.businessId = :businessId AND h.deleted = false")
    Optional<Holiday> findByIdAndBusinessId(@Param("id") Long id, @Param("businessId") Long businessId);

    @Query("SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END FROM Holiday h WHERE h.businessId = :businessId AND h.employeeId IS NULL AND h.deleted = false AND :date BETWEEN h.startDate AND h.endDate")
    boolean isBusinessHoliday(@Param("businessId") Long businessId, @Param("date") LocalDate date);
}
