package es.upm.miw.apaw.functionaltests.checklistmanagement;

import es.upm.miw.apaw.domain.model.checklistmanagement.Check;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static es.upm.miw.apaw.adapters.in.checklistmanagement.CheckResource.CHECKS;
import static es.upm.miw.apaw.config.seeders.CheckSeederForDev.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class CheckResourceFT {

    @LocalServerPort
    private int port;
    private RestTestClient client;

    @BeforeEach
    void setUp() {
        this.client = RestTestClient.bindToServer().baseUrl("http://localhost:" + this.port).build();
    }

    @Test
    void testCreateAndRead() {
        Check created = this.createCheck();
        assertThat(created.getId()).isNotNull();
        assertThat(created.getCreationDate()).isNotNull();
        assertThat(created.getTransfers()).isZero();
        Check stored = this.read(created.getId());
        assertThat(stored.getName()).isEqualTo(created.getName());
        assertThat(stored.getEstimatedTime()).isEqualTo(Duration.ofMinutes(40));
        assertThat(stored.getDueDate()).isEqualTo(created.getDueDate());
    }

    @Test
    void testCreateBlankName() {
        this.client.post().uri(CHECKS)
                .body(Map.of("name", " ", "description", "Invalid", "estimatedTime", "PT15M"))
                .exchange().expectStatus().isBadRequest();
    }

    @Test
    void testCreateDuplicate() {
        this.client.post().uri(CHECKS).body(CHECK_0)
                .exchange().expectStatus().isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void testFindAll() {
        this.client.get().uri(CHECKS).exchange().expectStatus().isOk()
                .expectBody(Check[].class)
                .value(checks -> assertThat(checks).extracting(Check::getId).containsSubsequence(ID_1, ID_2, ID_0));
    }

    @Test
    void testUpdateKeepsNameAndClearsOmittedDates() {
        Check check = this.createCheck();
        this.client.put().uri(CHECKS + "/" + check.getId())
                .body(Map.of("name", check.getName(), "description", "Updated", "estimatedTime", "PT1H"))
                .exchange().expectStatus().isOk();
        Check stored = this.read(check.getId());
        assertThat(stored.getDueDate()).isNull();
        assertThat(stored.getDescription()).isEqualTo("Updated");
        assertThat(stored.getEstimatedTime()).isEqualTo(Duration.ofHours(1));
    }

    @Test
    void testUpdateMissingCheck() {
        this.client.put().uri(CHECKS + "/" + UUID.randomUUID()).body(CHECK_0)
                .exchange().expectStatus().isNotFound();
    }

    @Test
    void testUpdateDuplicateName() {
        Check check = this.createCheck();
        this.client.put().uri(CHECKS + "/" + check.getId()).body(CHECK_1)
                .exchange().expectStatus().isEqualTo(HttpStatus.CONFLICT);
        assertThat(this.read(check.getId()).getName()).isEqualTo(check.getName());
    }

    @Test
    void testDelete() {
        String path = CHECKS + "/" + this.createCheck().getId();
        this.client.delete().uri(path).exchange().expectStatus().isNoContent().expectBody().isEmpty();
        this.client.get().uri(path).exchange().expectStatus().isNotFound();
    }

    @Test
    void testPatchDistinguishesMissingAndNullDates() {
        Check check = this.createCheck();
        String path = CHECKS + "/" + check.getId();
        this.client.patch().uri(path).body(Map.of("description", "Signed", "completionDate", "2026-02-10T10:00:00"))
                .exchange().expectStatus().isOk();
        assertThat(this.read(check.getId()).getDueDate()).isEqualTo(check.getDueDate());
        this.client.patch().uri(path).contentType(MediaType.APPLICATION_JSON).body("{\"dueDate\":null}")
                .exchange().expectStatus().isOk();
        Check stored = this.read(check.getId());
        assertThat(stored.getDueDate()).isNull();
        assertThat(stored.getCompletionDate()).isEqualTo(LocalDateTime.of(2026, 2, 10, 10, 0));
        assertThat(stored.getDescription()).isEqualTo("Signed");
        assertThat(stored.getName()).isEqualTo(check.getName());
    }

    @Test
    void testPatchDuplicateName() {
        Check check = this.createCheck();
        this.client.patch().uri(CHECKS + "/" + check.getId()).body(Map.of("name", CHECK_1.getName()))
                .exchange().expectStatus().isEqualTo(HttpStatus.CONFLICT);
        assertThat(this.read(check.getId()).getName()).isEqualTo(check.getName());
    }

    @Test
    void testPatchInvalidFields() {
        String path = CHECKS + "/" + this.createCheck().getId();
        this.client.patch().uri(path).body(Map.of("name", "  ")).exchange().expectStatus().isBadRequest();
        this.client.patch().uri(path).contentType(MediaType.APPLICATION_JSON).body("{\"estimatedTime\":null}")
                .exchange().expectStatus().isBadRequest();
    }

    @Test
    void testPatchMissingCheck() {
        this.client.patch().uri(CHECKS + "/" + UUID.randomUUID()).body(Map.of("description", "Updated"))
                .exchange().expectStatus().isNotFound();
    }

    private Check createCheck() {
        Check check = Check.builder()
                .name("Verify signature " + UUID.randomUUID())
                .description("Compare the signatures")
                .dueDate(LocalDateTime.of(2026, 2, 12, 12, 0))
                .estimatedTime(Duration.ofMinutes(40))
                .build();
        return this.client.post().uri(CHECKS).body(check)
                .exchange().expectStatus().isCreated()
                .expectBody(Check.class).returnResult().getResponseBody();
    }

    private Check read(UUID id) {
        return this.client.get().uri(CHECKS + "/" + id)
                .exchange().expectStatus().isOk()
                .expectBody(Check.class).returnResult().getResponseBody();
    }
}
