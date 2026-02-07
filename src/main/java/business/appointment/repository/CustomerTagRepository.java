package business.appointment.repository;

import business.appointment.entity.CustomerTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerTagRepository extends JpaRepository<CustomerTag, Long> {

    List<CustomerTag> findByBusinessIdAndDeletedFalseOrderByNameAsc(Long businessId);

    Optional<CustomerTag> findByBusinessIdAndIdAndDeletedFalse(Long businessId, Long id);

    Optional<CustomerTag> findByBusinessIdAndNameAndDeletedFalse(Long businessId, String name);

    boolean existsByBusinessIdAndNameAndDeletedFalse(Long businessId, String name);
}
