package es.upm.miw.apaw.domain.model.checklistmanagement;

import es.upm.miw.apaw.domain.model.UserSnapshot;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Checklist {

    @EqualsAndHashCode.Include
    private UUID id;

    @NotBlank
    private String title;

    @NotNull
    private String description;

    private LocalDateTime creationDate;

    private Boolean archived;

    private List<Check> checks;

    @NotNull
    private UserSnapshot author;

    public Checklist ofSummary() {
        return Checklist.builder()
                .id(this.id)
                .title(this.title)
                .creationDate(this.creationDate)
                .archived(this.archived)
                .author(UserSnapshot.builder()
                        .id(this.author.getId())
                        .firstName(this.author.getFirstName())
                        .build())
                .build();
    }

    public void doDefault() {
        this.id = UUID.randomUUID();
        this.creationDate = LocalDateTime.now();
        if (this.archived == null) {
            this.archived = false;
        }
        if (this.checks == null) {
            this.checks = new ArrayList<>();
        }
    }
}
