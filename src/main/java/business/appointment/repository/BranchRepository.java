package business.appointment.repository;

import business.appointment.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {

    @Query("SELECT b FROM Branch b WHERE b.businessId = :businessId AND b.deleted = false ORDER BY b.displayOrder, b.name")
    List<Branch> findByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT b FROM Branch b WHERE b.businessId = :businessId AND b.isActive = true AND b.deleted = false ORDER BY b.displayOrder, b.name")
    List<Branch> findActiveByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT b FROM Branch b WHERE b.id = :id AND b.businessId = :businessId AND b.deleted = false")
    Optional<Branch> findByIdAndBusinessId(@Param("id") Long id, @Param("businessId") Long businessId);

    @Query("SELECT b FROM Branch b WHERE b.branchCode = :branchCode AND b.deleted = false")
    Optional<Branch> findByBranchCode(@Param("branchCode") String branchCode);

    @Query("SELECT b FROM Branch b WHERE b.businessId = :businessId AND b.branchCode = :branchCode AND b.deleted = false")
    Optional<Branch> findByBusinessIdAndBranchCode(@Param("businessId") Long businessId, @Param("branchCode") String branchCode);

    @Query("SELECT b FROM Branch b WHERE b.businessId = :businessId AND b.isMain = true AND b.deleted = false")
    Optional<Branch> findMainBranchByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Branch b WHERE b.businessId = :businessId AND b.branchCode = :branchCode AND b.deleted = false")
    boolean existsByBusinessIdAndBranchCode(@Param("businessId") Long businessId, @Param("branchCode") String branchCode);

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Branch b WHERE b.businessId = :businessId AND b.branchCode = :branchCode AND b.id <> :excludeId AND b.deleted = false")
    boolean existsByBusinessIdAndBranchCodeExcludingId(@Param("businessId") Long businessId, @Param("branchCode") String branchCode, @Param("excludeId") Long excludeId);

    @Query("SELECT COUNT(b) FROM Branch b WHERE b.businessId = :businessId AND b.deleted = false")
    Integer countByBusinessId(@Param("businessId") Long businessId);
}
