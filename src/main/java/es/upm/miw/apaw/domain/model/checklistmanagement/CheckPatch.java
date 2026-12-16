package es.upm.miw.apaw.domain.model.checklistmanagement;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Pattern;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

public class CheckPatch {

    @Setter
    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?s).*\\S.*")
    private String name;

    @Setter
    @JsonSetter(nulls = Nulls.FAIL)
    private String description;

    @Setter
    @JsonSetter(nulls = Nulls.FAIL)
    private Duration estimatedTime;

    private LocalDateTime dueDate;
    private LocalDateTime completionDate;
    private boolean dueDatePresent;
    private boolean completionDatePresent;

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
        this.dueDatePresent = true;
    }

    public void setCompletionDate(LocalDateTime completionDate) {
        this.completionDate = completionDate;
        this.completionDatePresent = true;
    }

    public void applyTo(Check check) {
        if (this.name != null) {
            check.setName(this.name);
        }
        if (this.description != null) {
            check.setDescription(this.description);
        }
        if (this.estimatedTime != null) {
            check.setEstimatedTime(this.estimatedTime);
        }
        if (this.dueDatePresent) {
            check.setDueDate(this.dueDate);
        }
        if (this.completionDatePresent) {
            check.setCompletionDate(this.completionDate);
        }
    }
}
