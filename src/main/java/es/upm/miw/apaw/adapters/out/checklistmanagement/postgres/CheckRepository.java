package es.upm.miw.apaw.adapters.out.checklistmanagement.postgres;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CheckRepository extends JpaRepository<CheckEntity, UUID> {
    boolean existsByName(String name);

    List<CheckEntity> findAllByOrderByNameAsc();
}
