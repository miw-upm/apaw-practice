package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import es.upm.miw.apaw.domain.ports.out.checklistmanagement.ChecklistGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ChecklistAdapter implements ChecklistGateway {

    private final ChecklistRepository checklistRepository;
}
