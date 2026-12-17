package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.ChecklistGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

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
}
