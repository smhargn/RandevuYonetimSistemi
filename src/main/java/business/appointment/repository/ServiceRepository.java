package business.appointment.repository;

import business.appointment.entity.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {

    @Query("SELECT s FROM Service s WHERE s.businessId = :businessId AND s.deleted = false ORDER BY s.displayOrder, s.name")
    List<Service> findByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT s FROM Service s WHERE s.businessId = :businessId AND s.isActive = true AND s.deleted = false ORDER BY s.displayOrder, s.name")
    List<Service> findActiveByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT s FROM Service s WHERE s.categoryId = :categoryId AND s.deleted = false ORDER BY s.displayOrder, s.name")
    List<Service> findByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT s FROM Service s WHERE s.categoryId = :categoryId AND s.isActive = true AND s.deleted = false ORDER BY s.displayOrder, s.name")
    List<Service> findActiveByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT s FROM Service s WHERE s.id = :id AND s.deleted = false")
    Optional<Service> findByIdAndDeletedFalse(@Param("id") Long id);

    @Query("SELECT s FROM Service s WHERE s.id = :id AND s.businessId = :businessId AND s.deleted = false")
    Optional<Service> findByIdAndBusinessId(@Param("id") Long id, @Param("businessId") Long businessId);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Service s WHERE s.businessId = :businessId AND s.name = :name AND s.deleted = false")
    boolean existsByBusinessIdAndName(@Param("businessId") Long businessId, @Param("name") String name);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Service s WHERE s.businessId = :businessId AND s.name = :name AND s.id <> :excludeId AND s.deleted = false")
    boolean existsByBusinessIdAndNameExcludingId(@Param("businessId") Long businessId, @Param("name") String name, @Param("excludeId") Long excludeId);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Service s WHERE s.categoryId = :categoryId AND s.deleted = false")
    boolean existsByCategoryId(@Param("categoryId") Long categoryId);
}
