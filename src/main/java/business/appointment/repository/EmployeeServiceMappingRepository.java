package business.appointment.repository;

import business.appointment.entity.EmployeeServiceMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeServiceMappingRepository extends JpaRepository<EmployeeServiceMapping, Long> {

    @Query("SELECT esm FROM EmployeeServiceMapping esm WHERE esm.employeeId = :employeeId")
    List<EmployeeServiceMapping> findByEmployeeId(@Param("employeeId") Long employeeId);

    @Query("SELECT esm FROM EmployeeServiceMapping esm WHERE esm.serviceId = :serviceId")
    List<EmployeeServiceMapping> findByServiceId(@Param("serviceId") Long serviceId);

    @Query("SELECT esm.serviceId FROM EmployeeServiceMapping esm WHERE esm.employeeId = :employeeId")
    List<Long> findServiceIdsByEmployeeId(@Param("employeeId") Long employeeId);

    @Query("SELECT esm.employeeId FROM EmployeeServiceMapping esm WHERE esm.serviceId = :serviceId")
    List<Long> findEmployeeIdsByServiceId(@Param("serviceId") Long serviceId);

    @Modifying
    @Query("DELETE FROM EmployeeServiceMapping esm WHERE esm.employeeId = :employeeId")
    void deleteByEmployeeId(@Param("employeeId") Long employeeId);

    @Modifying
    @Query("DELETE FROM EmployeeServiceMapping esm WHERE esm.serviceId = :serviceId")
    void deleteByServiceId(@Param("serviceId") Long serviceId);

    @Query("SELECT CASE WHEN COUNT(esm) > 0 THEN true ELSE false END FROM EmployeeServiceMapping esm WHERE esm.employeeId = :employeeId AND esm.serviceId = :serviceId")
    boolean existsByEmployeeIdAndServiceId(@Param("employeeId") Long employeeId, @Param("serviceId") Long serviceId);
}
