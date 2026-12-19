package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import es.upm.miw.apaw.domain.model.UserSnapshot;
import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistFindCriteria;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistProgressReport;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.ChecklistGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ChecklistAdapter implements ChecklistGateway {

    private final ChecklistRepository checklistRepository;
    private final CheckRepository checkRepository;

    @Override
    public Checklist create(Checklist checklist) {
        ChecklistEntity entity = ChecklistEntity.builder()
                .id(checklist.getId())
                .title(checklist.getTitle())
                .description(checklist.getDescription())
                .creationDate(checklist.getCreationDate())
                .archived(checklist.getArchived())
                .authorId(checklist.getAuthor().getId())
                .checks(checklist.getChecks().stream()
                        .map(check -> this.checkRepository.getReferenceById(check.getId()))
                        .toList())
                .build();
        this.checklistRepository.save(entity);
        return checklist;
    }

    @Override
    public List<Checklist> find(ChecklistFindCriteria criteria) {
        Specification<ChecklistEntity> specification = (root, query, builder) -> criteria.hasArchived()
                ? builder.equal(root.get("archived"), criteria.getArchived()) : builder.conjunction();
        return this.checklistRepository.findAll(specification, Sort.by("title", "id")).stream()
                .filter(entity -> this.matchesChecks(entity, criteria))
                .map(this::toDomainSummary)
                .toList();
    }

    private boolean matchesChecks(ChecklistEntity entity, ChecklistFindCriteria criteria) {
        if (criteria.getHasPendingChecks() != null) {
            boolean pending = entity.getChecks().stream().anyMatch(check -> check.getCompletionDate() == null);
            if (pending != criteria.getHasPendingChecks()) {
                return false;
            }
        }
        return !criteria.hasCheckName() || entity.getChecks().stream()
                .anyMatch(check -> criteria.getCheckName().equals(check.getName()));
    }

    private Checklist toDomainSummary(ChecklistEntity entity) {
        return Checklist.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .creationDate(entity.getCreationDate())
                .archived(entity.getArchived())
                .author(UserSnapshot.builder().id(entity.getAuthorId()).build())
                .build();
    }

    @Override
    public List<ChecklistProgressReport> findProgressReport() {
        return this.checklistRepository.findProgressReport();
    }
}
