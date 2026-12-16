package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import es.upm.miw.apaw.domain.ports.out.checklistmanagement.CheckGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CheckAdapter implements CheckGateway {

    private final CheckRepository checkRepository;
}
