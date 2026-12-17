package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChecklistRepository extends JpaRepository<ChecklistEntity, UUID> {
    boolean existsByChecksId(UUID id);

    boolean existsByChecksIdIn(List<UUID> ids);
}
