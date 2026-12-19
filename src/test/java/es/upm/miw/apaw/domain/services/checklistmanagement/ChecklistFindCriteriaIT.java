package es.upm.miw.apaw.domain.services.checklistmanagement;

import es.upm.miw.apaw.domain.exceptions.NotFoundException;
import es.upm.miw.apaw.domain.model.UserSnapshot;
import es.upm.miw.apaw.domain.model.checklistmanagement.CheckPatch;
import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistFindCriteria;
import es.upm.miw.apaw.domain.model.checklistmanagement.CreationChecklist;
import es.upm.miw.apaw.domain.ports.out.user.UserFinder;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.CHECK_0;
import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.CHECK_2;
import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.ID_0;
import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.ID_1;
import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.ID_2;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ChecklistFindCriteriaIT {

    private final UserSnapshot alex = UserSnapshot.builder().id(UUID.randomUUID())
            .firstName("Alex").email("alex@example.org").build();
    private final UserSnapshot sam = UserSnapshot.builder().id(UUID.randomUUID()).firstName("Sam").build();

    @Autowired
    private ChecklistService checklistService;
    @Autowired
    private CheckService checkService;
    @Autowired
    private EntityManager entityManager;
    @MockitoBean
    private UserFinder userFinder;

    @BeforeEach
    void setUp() {
        when(this.userFinder.read(this.alex.getId())).thenReturn(this.alex);
        when(this.userFinder.read(this.sam.getId())).thenReturn(this.sam);
        this.create("Review", this.alex, false, List.of(ID_0, ID_1));
        this.create("Archive", this.sam, true, List.of(ID_2));
        this.create("Empty", this.alex, false, List.of());
        this.entityManager.flush();
        this.entityManager.clear();
        clearInvocations(this.userFinder);
        when(this.userFinder.findByIds(anySet())).thenReturn(List.of(this.sam, this.alex));
    }

    @Test
    void testFindAllReturnsOrderedSummariesWithOneAuthorLookup() {
        List<Checklist> results = this.checklistService.find(new ChecklistFindCriteria());

        assertThat(results).extracting(Checklist::getTitle).containsExactly("Archive", "Empty", "Review");
        assertThat(results).extracting(checklist -> checklist.getAuthor().getFirstName())
                .containsExactly("Sam", "Alex", "Alex");
        assertThat(results).allSatisfy(checklist -> {
            assertThat(checklist.getChecks()).isNull();
            assertThat(checklist.getAuthor().getEmail()).isNull();
        });
        verify(this.userFinder).findByIds(Set.of(this.alex.getId(), this.sam.getId()));
        verifyNoMoreInteractions(this.userFinder);
    }

    @Test
    void testFindNotArchivedIgnoresBlankStrings() {
        ChecklistFindCriteria criteria = ChecklistFindCriteria.builder()
                .archived(false).checkName(" ").authorFirstName("").build();
        assertThat(this.checklistService.find(criteria)).extracting(Checklist::getTitle)
                .containsExactly("Empty", "Review");
        verify(this.userFinder).findByIds(Set.of(this.alex.getId()));
    }

    @Test
    void testFindWithSeveralPendingChecksReturnsChecklistOnce() {
        ChecklistFindCriteria criteria = ChecklistFindCriteria.builder().hasPendingChecks(true).build();
        assertThat(this.checklistService.find(criteria)).extracting(Checklist::getTitle).containsExactly("Review");
    }

    @Test
    void testFindWithoutPendingChecksIncludesEmptyAndCompleted() {
        ChecklistFindCriteria criteria = ChecklistFindCriteria.builder().hasPendingChecks(false).build();
        assertThat(this.checklistService.find(criteria)).extracting(Checklist::getTitle)
                .containsExactly("Archive", "Empty");
    }

    @Test
    void testFindByAuthorFirstName() {
        ChecklistFindCriteria criteria = ChecklistFindCriteria.builder().authorFirstName("Alex").build();
        assertThat(this.checklistService.find(criteria)).extracting(Checklist::getTitle)
                .containsExactly("Empty", "Review");
    }

    @Test
    void testFindCombinesAllCriteria() {
        ChecklistFindCriteria criteria = ChecklistFindCriteria.builder().archived(true).hasPendingChecks(false)
                .checkName(CHECK_2.getName()).authorFirstName("Sam").build();
        assertThat(this.checklistService.find(criteria)).extracting(Checklist::getTitle).containsExactly("Archive");
        verify(this.userFinder).findByIds(Set.of(this.sam.getId()));
        verifyNoMoreInteractions(this.userFinder);
    }

    @Test
    void testFindNamedCompletedCheckWithAnotherCheckPending() {
        CheckPatch patch = new CheckPatch();
        patch.setCompletionDate(LocalDateTime.of(2026, 1, 25, 12, 0));
        this.checkService.patch(ID_0, patch);
        this.entityManager.flush();
        this.entityManager.clear();

        ChecklistFindCriteria criteria = ChecklistFindCriteria.builder()
                .checkName(CHECK_0.getName()).hasPendingChecks(true).build();
        assertThat(this.checklistService.find(criteria)).extracting(Checklist::getTitle).containsExactly("Review");
        criteria.setHasPendingChecks(false);
        assertThat(this.checklistService.find(criteria)).isEmpty();
    }

    @Test
    void testFindWithNoMatchingCheckSkipsAuthorLookup() {
        ChecklistFindCriteria criteria = ChecklistFindCriteria.builder().checkName("Unknown check").build();
        assertThat(this.checklistService.find(criteria)).isEmpty();
        verifyNoInteractions(this.userFinder);
    }

    @Test
    void testFindMissingAuthor() {
        when(this.userFinder.findByIds(anySet())).thenReturn(List.of(this.alex));
        assertThatThrownBy(() -> this.checklistService.find(new ChecklistFindCriteria()))
                .isInstanceOf(NotFoundException.class).hasMessageContaining(this.sam.getId().toString());
    }

    private void create(String title, UserSnapshot author, boolean archived, List<UUID> ids) {
        this.checklistService.create(CreationChecklist.builder()
                .title(title).description("Checklist for " + title).authorId(author.getId())
                .archived(archived).checkIds(ids).build());
    }
}
