package business.appointment.repository;

import business.appointment.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessRepository extends JpaRepository<Business, Long> {

    @Query("SELECT b FROM Business b WHERE b.email = :email AND b.deleted = false")
    Optional<Business> findByEmail(@Param("email") String email);

    @Query("SELECT b FROM Business b WHERE b.businessCode = :businessCode AND b.deleted = false")
    Optional<Business> findByBusinessCode(@Param("businessCode") String businessCode);

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Business b WHERE b.email = :email AND b.deleted = false")
    boolean existsByEmail(@Param("email") String email);

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Business b WHERE b.businessCode = :businessCode AND b.deleted = false")
    boolean existsByBusinessCode(@Param("businessCode") String businessCode);

    @Query("SELECT b FROM Business b WHERE b.id = :id AND b.deleted = false")
    Optional<Business> findByIdAndDeletedFalse(@Param("id") Long id);

    @Query("SELECT b FROM Business b WHERE b.email = :email AND b.deleted = false")
    Optional<Business> findByEmailAndDeletedFalse(@Param("email") String email);

    @Query("SELECT b FROM Business b WHERE b.businessCode = :businessCode AND b.deleted = false")
    Optional<Business> findByBusinessCodeAndDeletedFalse(@Param("businessCode") String businessCode);
}
