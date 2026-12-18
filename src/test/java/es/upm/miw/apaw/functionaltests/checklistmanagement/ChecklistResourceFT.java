package es.upm.miw.apaw.functionaltests.checklistmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import static es.upm.miw.apaw.adapters.in.checklistmanagement.ChecklistResource.CHECKLISTS;
import static es.upm.miw.apaw.adapters.in.checklistmanagement.ChecklistResource.REPORT;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ChecklistResourceFT {

    @LocalServerPort
    private int port;

    @Test
    void testProgressReportReturnsJsonArray() {
        RestTestClient client = RestTestClient.bindToServer().baseUrl("http://localhost:" + this.port).build();
        client.get().uri(CHECKLISTS + REPORT).exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody().jsonPath("$").isArray();
    }
}
