package es.upm.miw.apaw.config.seeders;

import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.CheckEntity;
import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.CheckRepository;
import es.upm.miw.apaw.domain.model.checklistmanagement.Check;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Log4j2
@Component
@Profile({"dev", "test"})
@Order(1)
@RequiredArgsConstructor
public class CheckSeederForDev implements ApplicationRunner {

    private static final String PREFIX = "ccc31900-3be4-4a49-b7a2-19cfccae";
    public static final UUID ID_0 = UUID.fromString(PREFIX + "0000");
    public static final Check CHECK_0 = Check.builder()
            .id(ID_0)
            .name("Verify client identity")
            .description("Compare the identity document with the client file")
            .creationDate(LocalDateTime.of(2026, 1, 12, 9, 0))
            .estimatedTime(Duration.ofMinutes(15))
            .transfers(0)
            .build();

    public static final UUID ID_1 = UUID.fromString(PREFIX + "0001");
    public static final Check CHECK_1 = Check.builder()
            .id(ID_1)
            .name("Collect signed documents")
            .description("Request the signed power of attorney")
            .creationDate(LocalDateTime.of(2026, 1, 12, 10, 0))
            .dueDate(LocalDateTime.of(2026, 1, 16, 12, 0))
            .estimatedTime(Duration.ofMinutes(30))
            .transfers(0)
            .build();

    public static final UUID ID_2 = UUID.fromString(PREFIX + "0002");
    public static final Check CHECK_2 = Check.builder()
            .id(ID_2)
            .name("Review case file")
            .description("Review the evidence before the hearing")
            .creationDate(LocalDateTime.of(2026, 1, 15, 9, 0))
            .dueDate(LocalDateTime.of(2026, 1, 20, 12, 0))
            .completionDate(LocalDateTime.of(2026, 1, 19, 11, 0))
            .estimatedTime(Duration.ofHours(2))
            .transfers(1)
            .build();

    private final CheckRepository checkRepository;

    @Override
    public void run(ApplicationArguments args) {
        List<CheckEntity> checks = List.of(CHECK_0, CHECK_1, CHECK_2).stream()
                .filter(check -> !this.checkRepository.existsById(check.getId()))
                .map(CheckEntity::new)
                .toList();
        this.checkRepository.saveAll(checks);
        log.warn("Initial load: {} checks added", checks.size());
    }
}
