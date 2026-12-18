package es.upm.miw.apaw.domain.services.checklistmanagement;

import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.CheckEntity;
import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.CheckRepository;
import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.ChecklistEntity;
import es.upm.miw.apaw.adapters.out.checklistmanagement.postgres.ChecklistRepository;
import es.upm.miw.apaw.domain.exceptions.BadRequestException;
import es.upm.miw.apaw.domain.exceptions.ConflictException;
import es.upm.miw.apaw.domain.exceptions.NotFoundException;
import es.upm.miw.apaw.domain.model.UserSnapshot;
import es.upm.miw.apaw.domain.model.checklistmanagement.Check;
import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistProgressReport;
import es.upm.miw.apaw.domain.model.checklistmanagement.CreationChecklist;
import es.upm.miw.apaw.domain.ports.out.user.UserFinder;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.ID_0;
import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.ID_1;
import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.ID_2;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ChecklistServiceIT {

    private final UserSnapshot author = UserSnapshot.builder().id(UUID.randomUUID()).firstName("Alex").build();

    @Autowired
    private ChecklistService checklistService;
    @Autowired
    private ChecklistRepository checklistRepository;
    @Autowired
    private CheckRepository checkRepository;
    @Autowired
    private EntityManager entityManager;
    @MockitoBean
    private UserFinder userFinder;

    @Test
    void testCreateAssociatesExistingChecksAndReadsAuthorOnce() {
        when(this.userFinder.read(this.author.getId())).thenReturn(this.author);
        long count = this.checkRepository.count();
        Checklist result = this.checklistService.create(this.creation(List.of(ID_2, ID_0, ID_1)));

        assertThat(result.getCreationDate()).isNotNull();
        assertThat(result.getArchived()).isFalse();
        assertThat(result.getAuthor()).isEqualTo(this.author);
        assertThat(result.getChecks()).extracting(Check::getId).containsExactly(ID_2, ID_0, ID_1);
        verify(this.userFinder).read(this.author.getId());
        verifyNoMoreInteractions(this.userFinder);

        ChecklistEntity stored = this.reload(result.getId());
        assertThat(stored.getAuthorId()).isEqualTo(this.author.getId());
        assertThat(stored.getTitle()).isEqualTo(result.getTitle());
        assertThat(stored.getDescription()).isEqualTo(result.getDescription());
        assertThat(stored.getChecks()).extracting(CheckEntity::getId).containsExactlyInAnyOrder(ID_2, ID_0, ID_1);
        assertThat(this.checkRepository.count()).isEqualTo(count);
    }

    @Test
    void testCreateWithoutCheckIds() {
        when(this.userFinder.read(this.author.getId())).thenReturn(this.author);
        Checklist result = this.checklistService.create(this.creation(null));
        assertThat(result.getChecks()).isEmpty();
        assertThat(this.reload(result.getId()).getChecks()).isEmpty();
    }

    @Test
    void testCreateArchivedWithEmptyList() {
        when(this.userFinder.read(this.author.getId())).thenReturn(this.author);
        CreationChecklist creation = this.creation(List.of());
        creation.setArchived(true);
        Checklist result = this.checklistService.create(creation);
        assertThat(this.reload(result.getId()).getArchived()).isTrue();
    }

    @Test
    void testMissingAuthor() {
        when(this.userFinder.read(this.author.getId())).thenThrow(new NotFoundException("Unknown author"));
        assertThatThrownBy(() -> this.checklistService.create(this.creation(List.of(ID_0))))
                .isInstanceOf(NotFoundException.class).hasMessageContaining("Unknown author");
        verify(this.userFinder).read(this.author.getId());
    }

    @Test
    void testMissingCheck() {
        when(this.userFinder.read(this.author.getId())).thenReturn(this.author);
        UUID missing = UUID.randomUUID();
        assertThatThrownBy(() -> this.checklistService.create(this.creation(List.of(ID_0, missing))))
                .isInstanceOf(NotFoundException.class).hasMessageContaining(missing.toString());
        assertThat(this.checklistRepository.existsByChecksId(ID_0)).isFalse();
    }

    @Test
    void testDuplicateCheckIds() {
        assertThatThrownBy(() -> this.checklistService.create(this.creation(List.of(ID_0, ID_0))))
                .isInstanceOf(BadRequestException.class);
        verifyNoInteractions(this.userFinder);
    }

    @Test
    void testCreateDoesNotMoveChecksFromAnotherChecklist() {
        when(this.userFinder.read(this.author.getId())).thenReturn(this.author);
        Checklist original = this.checklistService.create(this.creation(List.of(ID_0)));
        this.entityManager.flush();
        this.entityManager.clear();

        assertThatThrownBy(() -> this.checklistService.create(this.creation(List.of(ID_0, ID_1))))
                .isInstanceOf(ConflictException.class);
        assertThat(this.reload(original.getId()).getChecks()).extracting(CheckEntity::getId).containsExactly(ID_0);
        assertThat(this.checklistRepository.existsByChecksId(ID_1)).isFalse();
    }

    @Test
    void testProgressReportGroupsByChecklistAndOrdersByTotalChecks() {
        when(this.userFinder.read(this.author.getId())).thenReturn(this.author);
        UUID empty = this.createChecklist("Empty", List.of());
        UUID pending = this.createChecklist("Review", List.of(ID_1));
        UUID mixed = this.createChecklist("Review", List.of(ID_0, ID_2));

        List<ChecklistProgressReport> report = this.checklistService.findProgressReport();

        assertThat(report).containsSubsequence(
                new ChecklistProgressReport(mixed, "Review", 2, 1),
                new ChecklistProgressReport(pending, "Review", 1, 0),
                new ChecklistProgressReport(empty, "Empty", 0, 0));
        assertThat(report).extracting(ChecklistProgressReport::getChecklistId).doesNotHaveDuplicates();
        verify(this.userFinder, times(3)).read(this.author.getId());
        verifyNoMoreInteractions(this.userFinder);
    }

    @Test
    void testProgressReportOrdersEqualTotalsByTitle() {
        when(this.userFinder.read(this.author.getId())).thenReturn(this.author);
        UUID review = this.createChecklist("Review", List.of(ID_0));
        UUID archive = this.createChecklist("Archive", List.of(ID_2));

        assertThat(this.checklistService.findProgressReport()).containsSubsequence(
                new ChecklistProgressReport(archive, "Archive", 1, 1),
                new ChecklistProgressReport(review, "Review", 1, 0));
    }

    private UUID createChecklist(String title, List<UUID> ids) {
        CreationChecklist creation = this.creation(ids);
        creation.setTitle(title);
        return this.checklistService.create(creation).getId();
    }

    private ChecklistEntity reload(UUID id) {
        this.entityManager.flush();
        this.entityManager.clear();
        return this.checklistRepository.findById(id).orElseThrow();
    }

    private CreationChecklist creation(List<UUID> ids) {
        return CreationChecklist.builder()
                .title("Case review " + UUID.randomUUID())
                .description("Review the case before the hearing")
                .authorId(this.author.getId())
                .checkIds(ids)
                .build();
    }
}
