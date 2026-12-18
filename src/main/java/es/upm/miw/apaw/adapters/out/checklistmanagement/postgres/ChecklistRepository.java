package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ChecklistRepository extends JpaRepository<ChecklistEntity, UUID> {
    boolean existsByChecksId(UUID id);

    boolean existsByChecksIdIn(List<UUID> ids);

    @Query("""
            select checklist.id as checklistId, checklist.title as title,
                   item.id as checkId, item.completionDate as completionDate
            from ChecklistEntity checklist
            left join checklist.checks item
            """)
    List<CheckProgress> findCheckProgress();

    interface CheckProgress {
        UUID getChecklistId();

        String getTitle();

        UUID getCheckId();

        LocalDateTime getCompletionDate();
    }
}
