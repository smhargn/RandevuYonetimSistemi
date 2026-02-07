package business.appointment.repository;

import business.appointment.entity.CustomerNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerNoteRepository extends JpaRepository<CustomerNote, Long> {

    List<CustomerNote> findByBusinessIdAndUserIdAndDeletedFalseOrderByCreatedAtDesc(Long businessId, Long userId);

    List<CustomerNote> findByBusinessIdAndDeletedFalseOrderByCreatedAtDesc(Long businessId);

    long countByBusinessIdAndUserIdAndDeletedFalse(Long businessId, Long userId);
}
