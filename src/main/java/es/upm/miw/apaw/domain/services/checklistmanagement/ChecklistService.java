package es.upm.miw.apaw.domain.services.checklistmanagement;

import es.upm.miw.apaw.domain.exceptions.BadRequestException;
import es.upm.miw.apaw.domain.exceptions.ConflictException;
import es.upm.miw.apaw.domain.exceptions.NotFoundException;
import es.upm.miw.apaw.domain.model.UserSnapshot;
import es.upm.miw.apaw.domain.model.checklistmanagement.Check;
import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistFindCriteria;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistProgressReport;
import es.upm.miw.apaw.domain.model.checklistmanagement.CreationChecklist;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.CheckGateway;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.ChecklistGateway;
import es.upm.miw.apaw.domain.ports.out.user.UserFinder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChecklistService {

    private final ChecklistGateway checklistGateway;
    private final CheckGateway checkGateway;
    private final UserFinder userFinder;

    @Transactional
    public Checklist create(CreationChecklist creation) {
        List<UUID> ids = creation.getCheckIds() == null ? List.of() : creation.getCheckIds();
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new BadRequestException("Duplicate check IDs in checklist");
        }
        Checklist checklist = Checklist.builder()
                .title(creation.getTitle())
                .description(creation.getDescription())
                .archived(creation.getArchived())
                .author(this.userFinder.read(creation.getAuthorId()))
                .checks(this.readChecks(ids))
                .build();
        checklist.doDefault();
        return this.checklistGateway.create(checklist);
    }

    public List<Checklist> find(ChecklistFindCriteria criteria) {
        List<Checklist> checklists = this.checklistGateway.find(criteria);
        if (checklists.isEmpty()) {
            return List.of();
        }
        Set<UUID> authorIds = checklists.stream()
                .map(checklist -> checklist.getAuthor().getId())
                .collect(Collectors.toSet());
        Map<UUID, UserSnapshot> authors = this.userFinder.findByIds(authorIds).stream()
                .collect(Collectors.toMap(UserSnapshot::getId, Function.identity()));
        return checklists.stream()
                .map(checklist -> this.enrichAuthor(checklist, authors))
                .filter(checklist -> !criteria.hasAuthorFirstName()
                        || criteria.getAuthorFirstName().equals(checklist.getAuthor().getFirstName()))
                .map(Checklist::ofSummary)
                .toList();
    }

    private Checklist enrichAuthor(Checklist checklist, Map<UUID, UserSnapshot> authors) {
        UUID authorId = checklist.getAuthor().getId();
        UserSnapshot author = authors.get(authorId);
        if (author == null) {
            throw new NotFoundException("Author id not found: " + authorId);
        }
        checklist.setAuthor(author);
        return checklist;
    }

    @Transactional(readOnly = true)
    public List<ChecklistProgressReport> findProgressReport() {
        return this.checklistGateway.findProgressReport();
    }

    private List<Check> readChecks(List<UUID> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<UUID, Check> checks = this.checkGateway.findByIdsForUpdate(ids).stream()
                .collect(Collectors.toMap(Check::getId, Function.identity()));
        for (UUID id : ids) {
            if (!checks.containsKey(id)) {
                throw new NotFoundException("Check id not found: " + id);
            }
        }
        if (this.checkGateway.isAnyReferenced(ids)) {
            throw new ConflictException("One or more checks already belong to a checklist");
        }
        return ids.stream().map(checks::get).toList();
    }
}
