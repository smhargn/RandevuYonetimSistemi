package business.appointment.repository;

import business.appointment.entity.WorkingHoursTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkingHoursTemplateRepository extends JpaRepository<WorkingHoursTemplate, Long> {

    @Query("SELECT w FROM WorkingHoursTemplate w WHERE w.businessId = :businessId AND w.employeeId IS NULL AND w.deleted = false ORDER BY w.dayOfWeek")
    List<WorkingHoursTemplate> findBusinessWorkingHours(@Param("businessId") Long businessId);

    @Query("SELECT w FROM WorkingHoursTemplate w WHERE w.businessId = :businessId AND w.employeeId = :employeeId AND w.deleted = false ORDER BY w.dayOfWeek")
    List<WorkingHoursTemplate> findEmployeeWorkingHours(@Param("businessId") Long businessId, @Param("employeeId") Long employeeId);

    @Query("SELECT w FROM WorkingHoursTemplate w WHERE w.businessId = :businessId AND w.employeeId IS NULL AND w.dayOfWeek = :dayOfWeek AND w.deleted = false")
    Optional<WorkingHoursTemplate> findBusinessWorkingHoursByDay(@Param("businessId") Long businessId, @Param("dayOfWeek") DayOfWeek dayOfWeek);

    @Query("SELECT w FROM WorkingHoursTemplate w WHERE w.businessId = :businessId AND w.employeeId = :employeeId AND w.dayOfWeek = :dayOfWeek AND w.deleted = false")
    Optional<WorkingHoursTemplate> findEmployeeWorkingHoursByDay(@Param("businessId") Long businessId, @Param("employeeId") Long employeeId, @Param("dayOfWeek") DayOfWeek dayOfWeek);

    @Query("SELECT w FROM WorkingHoursTemplate w WHERE w.id = :id AND w.businessId = :businessId AND w.deleted = false")
    Optional<WorkingHoursTemplate> findByIdAndBusinessId(@Param("id") Long id, @Param("businessId") Long businessId);
}
