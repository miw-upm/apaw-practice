package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.UUID;

public interface CheckRepository extends JpaRepository<CheckEntity, UUID> {
    boolean existsByName(String name);

    List<CheckEntity> findAllByOrderByNameAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<CheckEntity> findByIdInOrderByIdAsc(List<UUID> ids);
}
