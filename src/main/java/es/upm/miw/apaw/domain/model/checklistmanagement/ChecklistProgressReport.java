package es.upm.miw.apaw.domain.model.checklistmanagement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChecklistProgressReport {
    private UUID checklistId;
    private String title;
    private long totalChecks;
    private long completedChecks;
}
