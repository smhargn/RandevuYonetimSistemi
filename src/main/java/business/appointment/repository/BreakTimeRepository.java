package business.appointment.repository;

import business.appointment.entity.BreakTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BreakTimeRepository extends JpaRepository<BreakTime, Long> {

    @Query("SELECT b FROM BreakTime b WHERE b.workingHoursId = :workingHoursId ORDER BY b.startTime")
    List<BreakTime> findByWorkingHoursId(@Param("workingHoursId") Long workingHoursId);

    @Modifying
    @Query("DELETE FROM BreakTime b WHERE b.workingHoursId = :workingHoursId")
    void deleteByWorkingHoursId(@Param("workingHoursId") Long workingHoursId);
}
