package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistProgressReport;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.ChecklistGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
    public List<ChecklistProgressReport> findProgressReport() {
        Map<UUID, ChecklistProgressReport> reports = new HashMap<>();
        for (ChecklistRepository.CheckProgress row : this.checklistRepository.findCheckProgress()) {
            ChecklistProgressReport report = reports.computeIfAbsent(row.getChecklistId(),
                    id -> new ChecklistProgressReport(id, row.getTitle(), 0, 0));
            if (row.getCheckId() != null) {
                report.setTotalChecks(report.getTotalChecks() + 1);
            }
            if (row.getCompletionDate() != null) {
                report.setCompletedChecks(report.getCompletedChecks() + 1);
            }
        }
        return reports.values().stream()
                .sorted(Comparator.comparingLong(ChecklistProgressReport::getTotalChecks).reversed()
                        .thenComparing(ChecklistProgressReport::getTitle)
                        .thenComparing(report -> report.getChecklistId().toString()))
                .toList();
    }
}
