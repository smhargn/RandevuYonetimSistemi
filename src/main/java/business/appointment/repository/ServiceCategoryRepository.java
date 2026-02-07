package business.appointment.repository;

import business.appointment.entity.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {

    @Query("SELECT sc FROM ServiceCategory sc WHERE sc.businessId = :businessId AND sc.deleted = false ORDER BY sc.displayOrder, sc.name")
    List<ServiceCategory> findByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT sc FROM ServiceCategory sc WHERE sc.businessId = :businessId AND sc.isActive = true AND sc.deleted = false ORDER BY sc.displayOrder, sc.name")
    List<ServiceCategory> findActiveByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT sc FROM ServiceCategory sc WHERE sc.id = :id AND sc.deleted = false")
    Optional<ServiceCategory> findByIdAndDeletedFalse(@Param("id") Long id);

    @Query("SELECT sc FROM ServiceCategory sc WHERE sc.id = :id AND sc.businessId = :businessId AND sc.deleted = false")
    Optional<ServiceCategory> findByIdAndBusinessId(@Param("id") Long id, @Param("businessId") Long businessId);

    @Query("SELECT CASE WHEN COUNT(sc) > 0 THEN true ELSE false END FROM ServiceCategory sc WHERE sc.businessId = :businessId AND sc.name = :name AND sc.deleted = false")
    boolean existsByBusinessIdAndName(@Param("businessId") Long businessId, @Param("name") String name);

    @Query("SELECT CASE WHEN COUNT(sc) > 0 THEN true ELSE false END FROM ServiceCategory sc WHERE sc.businessId = :businessId AND sc.name = :name AND sc.id <> :excludeId AND sc.deleted = false")
    boolean existsByBusinessIdAndNameExcludingId(@Param("businessId") Long businessId, @Param("name") String name, @Param("excludeId") Long excludeId);
}
