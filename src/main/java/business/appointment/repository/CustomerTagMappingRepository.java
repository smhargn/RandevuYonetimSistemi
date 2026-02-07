package business.appointment.repository;

import business.appointment.entity.CustomerTagMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerTagMappingRepository extends JpaRepository<CustomerTagMapping, Long> {

    List<CustomerTagMapping> findByBusinessIdAndUserId(Long businessId, Long userId);

    List<CustomerTagMapping> findByBusinessIdAndTagId(Long businessId, Long tagId);

    Optional<CustomerTagMapping> findByBusinessIdAndUserIdAndTagId(Long businessId, Long userId, Long tagId);

    void deleteByBusinessIdAndUserIdAndTagId(Long businessId, Long userId, Long tagId);

    @Query("SELECT DISTINCT m.userId FROM CustomerTagMapping m WHERE m.businessId = :businessId AND m.tagId IN :tagIds")
    List<Long> findUserIdsByBusinessIdAndTagIds(@Param("businessId") Long businessId, @Param("tagIds") List<Long> tagIds);
}
