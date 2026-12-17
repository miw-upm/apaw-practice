package es.upm.miw.apaw.domain.services.checklistmanagement;

import es.upm.miw.apaw.domain.exceptions.BadRequestException;
import es.upm.miw.apaw.domain.exceptions.ConflictException;
import es.upm.miw.apaw.domain.exceptions.NotFoundException;
import es.upm.miw.apaw.domain.model.checklistmanagement.Check;
import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.CreationChecklist;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.CheckGateway;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.ChecklistGateway;
import es.upm.miw.apaw.domain.ports.out.user.UserFinder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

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
                .checks(ids.stream().map(this::readCheck).toList())
                .build();
        checklist.doDefault();
        return this.checklistGateway.create(checklist);
    }

    private Check readCheck(UUID id) {
        Check check = this.checkGateway.read(id)
                .orElseThrow(() -> new NotFoundException("Check id not found: " + id));
        if (this.checkGateway.isReferenced(id)) {
            throw new ConflictException("Check already belongs to a checklist: " + id);
        }
        return check;
    }
}
