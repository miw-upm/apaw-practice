package es.upm.miw.apaw.domain.services.checklistmanagement;

import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.CheckEntity;
import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.CheckRepository;
import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.ChecklistEntity;
import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.ChecklistRepository;
import es.upm.miw.apaw.domain.exceptions.ConflictException;
import es.upm.miw.apaw.domain.exceptions.NotFoundException;
import es.upm.miw.apaw.domain.model.checklistmanagement.Check;
import es.upm.miw.apaw.domain.model.checklistmanagement.CheckPatch;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CheckServiceIT {

    @Autowired
    private CheckService checkService;
    @Autowired
    private CheckRepository checkRepository;
    @Autowired
    private ChecklistRepository checklistRepository;

    @Test
    void testCreateAssignsSystemFields() {
        Check input = this.newCheck();
        input.setId(ID_0);
        input.setCreationDate(CHECK_0.getCreationDate());
        input.setTransfers(5);
        Check created = this.checkService.create(input);
        assertThat(created.getId()).isNotNull().isNotEqualTo(ID_0);
        assertThat(created.getCreationDate()).isNotNull().isNotEqualTo(CHECK_0.getCreationDate());
        assertThat(created.getTransfers()).isZero();
        assertThat(this.checkService.read(ID_0)).usingRecursiveComparison().isEqualTo(CHECK_0);
    }

    @Test
    void testCreateDuplicateName() {
        Check duplicate = this.newCheck();
        duplicate.setName(CHECK_0.getName());
        assertThatThrownBy(() -> this.checkService.create(duplicate))
                .isInstanceOf(ConflictException.class).hasMessageContaining(CHECK_0.getName());
    }

    @Test
    void testReadMissingCheck() {
        UUID id = UUID.randomUUID();
        assertThatThrownBy(() -> this.checkService.read(id))
                .isInstanceOf(NotFoundException.class).hasMessageContaining(id.toString());
    }

    @Test
    void testUpdateReplacesEditableFieldsOnly() {
        Check replacement = this.newCheck();
        replacement.setId(ID_0);
        replacement.setTransfers(12);
        this.checkService.update(ID_2, replacement);
        Check stored = this.checkService.read(ID_2);
        assertThat(stored.getName()).isEqualTo(replacement.getName());
        assertThat(stored.getDescription()).isEqualTo(replacement.getDescription());
        assertThat(stored.getEstimatedTime()).isEqualTo(replacement.getEstimatedTime());
        assertThat(stored.getDueDate()).isNull();
        assertThat(stored.getCompletionDate()).isNull();
        assertThat(stored.getCreationDate()).isEqualTo(CHECK_2.getCreationDate());
        assertThat(stored.getTransfers()).isEqualTo(CHECK_2.getTransfers());
    }

    @Test
    void testDeleteReferencedCheck() {
        CheckEntity check = this.checkRepository.getReferenceById(ID_1);
        ChecklistEntity checklist = ChecklistEntity.builder()
                .id(UUID.randomUUID())
                .title("Client intake")
                .description("Prepare the initial meeting")
                .creationDate(LocalDateTime.of(2026, 1, 12, 11, 0))
                .archived(false)
                .checks(List.of(check))
                .authorId(UUID.randomUUID())
                .build();
        this.checklistRepository.saveAndFlush(checklist);
        assertThatThrownBy(() -> this.checkService.delete(ID_1))
                .isInstanceOf(ConflictException.class).hasMessageContaining(ID_1.toString());
        assertThat(this.checkRepository.existsById(ID_1)).isTrue();
    }

    @Test
    void testFindAllIncludesNewCheckInNameOrder() {
        Check extra = this.checkService.create(this.newCheck());
        List<Check> checks = this.checkService.findAll();
        assertThat(checks).extracting(Check::getId).contains(ID_0, ID_1, ID_2, extra.getId());
        assertThat(checks).extracting(Check::getName).isSorted();
    }

    @Test
    void testPatchChangesOnlyRequestedFields() {
        CheckPatch patch = new CheckPatch();
        patch.setCompletionDate(null);
        patch.setEstimatedTime(Duration.ofMinutes(90));
        this.checkService.patch(ID_2, patch);
        Check stored = this.checkService.read(ID_2);
        assertThat(stored.getCompletionDate()).isNull();
        assertThat(stored.getEstimatedTime()).isEqualTo(Duration.ofMinutes(90));
        assertThat(stored).usingRecursiveComparison()
                .ignoringFields("estimatedTime", "completionDate").isEqualTo(CHECK_2);
    }

    private Check newCheck() {
        return Check.builder()
                .name("Prepare evidence " + UUID.randomUUID())
                .description("Index the exhibits")
                .estimatedTime(Duration.ofMinutes(45))
                .build();
    }
}
