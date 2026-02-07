package business.appointment.repository;

import business.appointment.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("SELECT e FROM Employee e WHERE e.businessId = :businessId AND e.deleted = false ORDER BY e.displayOrder, e.name")
    List<Employee> findByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT e FROM Employee e WHERE e.businessId = :businessId AND e.isActive = true AND e.deleted = false ORDER BY e.displayOrder, e.name")
    List<Employee> findActiveByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT e FROM Employee e WHERE e.id = :id AND e.deleted = false")
    Optional<Employee> findByIdAndDeletedFalse(@Param("id") Long id);

    @Query("SELECT e FROM Employee e WHERE e.id = :id AND e.businessId = :businessId AND e.deleted = false")
    Optional<Employee> findByIdAndBusinessId(@Param("id") Long id, @Param("businessId") Long businessId);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Employee e WHERE e.businessId = :businessId AND e.email = :email AND e.deleted = false")
    boolean existsByBusinessIdAndEmail(@Param("businessId") Long businessId, @Param("email") String email);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Employee e WHERE e.businessId = :businessId AND e.email = :email AND e.id <> :excludeId AND e.deleted = false")
    boolean existsByBusinessIdAndEmailExcludingId(@Param("businessId") Long businessId, @Param("email") String email, @Param("excludeId") Long excludeId);
}
