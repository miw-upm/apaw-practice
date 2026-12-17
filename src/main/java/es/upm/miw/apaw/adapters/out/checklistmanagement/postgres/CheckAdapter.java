package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import es.upm.miw.apaw.domain.model.checklistmanagement.Check;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.CheckGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CheckAdapter implements CheckGateway {

    private final CheckRepository checkRepository;
    private final ChecklistRepository checklistRepository;

    @Override
    public Check save(Check check) {
        return this.checkRepository.save(new CheckEntity(check)).toDomain();
    }

    @Override
    public Optional<Check> read(UUID id) {
        return this.checkRepository.findById(id).map(CheckEntity::toDomain);
    }

    @Override
    public List<Check> findByIdsForUpdate(List<UUID> ids) {
        return this.checkRepository.findByIdInOrderByIdAsc(ids).stream()
                .map(CheckEntity::toDomain)
                .toList();
    }

    @Override
    public boolean isAnyReferenced(List<UUID> ids) {
        return this.checklistRepository.existsByChecksIdIn(ids);
    }

    @Override
    public List<Check> findAll() {
        return this.checkRepository.findAllByOrderByNameAsc().stream()
                .map(CheckEntity::toDomain)
                .toList();
    }

    @Override
    public boolean existsByName(String name) {
        return this.checkRepository.existsByName(name);
    }

    @Override
    public boolean isReferenced(UUID id) {
        return this.checklistRepository.existsByChecksId(id);
    }

    @Override
    public void delete(UUID id) {
        this.checkRepository.deleteById(id);
    }
}
