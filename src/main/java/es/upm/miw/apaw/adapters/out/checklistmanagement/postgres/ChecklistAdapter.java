package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import es.upm.miw.apaw.domain.model.UserSnapshot;
import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistFindCriteria;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistProgressReport;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.ChecklistGateway;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Subquery;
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
        return this.checklistRepository.findAll(this.buildSpecification(criteria), Sort.by("title", "id")).stream()
                .map(this::toDomainSummary)
                .toList();
    }

    private Specification<ChecklistEntity> buildSpecification(ChecklistFindCriteria criteria) {
        Specification<ChecklistEntity> specification = (root, query, builder) -> builder.conjunction();
        if (criteria.hasArchived()) {
            specification = specification.and((root, query, builder) ->
                    builder.equal(root.get("archived"), criteria.getArchived()));
        }
        if (criteria.hasCheckName()) {
            specification = specification.and((root, query, builder) ->
                    builder.equal(root.join("checks").get("name"), criteria.getCheckName()));
        }
        if (criteria.getHasPendingChecks() != null) {
            specification = specification.and(this.hasPendingChecks(criteria.getHasPendingChecks()));
        }
        return specification;
    }

    private Specification<ChecklistEntity> hasPendingChecks(boolean pending) {
        return (root, query, builder) -> {
            Subquery<Integer> subquery = query.subquery(Integer.class);
            Join<ChecklistEntity, CheckEntity> check = subquery.correlate(root).join("checks");
            subquery.select(builder.literal(1)).where(builder.isNull(check.get("completionDate")));
            return pending ? builder.exists(subquery) : builder.not(builder.exists(subquery));
        };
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
