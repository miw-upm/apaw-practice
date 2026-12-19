package es.upm.miw.apaw.domain.model.checklistmanagement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChecklistFindCriteria {

    private Boolean archived;
    private Boolean hasPendingChecks;
    private String checkName;
    private String authorFirstName;

    public boolean hasArchived() {
        return this.archived != null;
    }

    public boolean hasCheckName() {
        return this.checkName != null && !this.checkName.isBlank();
    }

    public boolean hasAuthorFirstName() {
        return this.authorFirstName != null && !this.authorFirstName.isBlank();
    }
}
