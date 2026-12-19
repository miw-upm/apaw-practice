package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistProgressReport;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ChecklistRepository extends JpaRepository<ChecklistEntity, UUID>,
        JpaSpecificationExecutor<ChecklistEntity> {

    @Override
    @EntityGraph(attributePaths = "checks")
    List<ChecklistEntity> findAll(Specification<ChecklistEntity> specification, Sort sort);

    boolean existsByChecksId(UUID id);

    boolean existsByChecksIdIn(List<UUID> ids);

    @Query("""
            select new es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistProgressReport(
                checklist.id, checklist.title, count(item.id), count(item.completionDate)
            )
            from ChecklistEntity checklist
            left join checklist.checks item
            group by checklist.id, checklist.title
            order by count(item.id) desc, checklist.title asc, checklist.id asc
            """)
    List<ChecklistProgressReport> findProgressReport();
}
