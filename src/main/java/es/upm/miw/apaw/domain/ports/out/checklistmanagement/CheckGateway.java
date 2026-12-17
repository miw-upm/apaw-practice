package es.upm.miw.apaw.domain.ports.out.checklistmanagement;

import es.upm.miw.apaw.domain.model.checklistmanagement.Check;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CheckGateway {
    Check save(Check check);

    Optional<Check> read(UUID id);

    List<Check> findByIdsForUpdate(List<UUID> ids);

    boolean isAnyReferenced(List<UUID> ids);

    List<Check> findAll();

    boolean existsByName(String name);

    boolean isReferenced(UUID id);

    void delete(UUID id);
}
