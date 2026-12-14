package es.upm.miw.apaw.domain.model.checklistmanagement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Check {

    @EqualsAndHashCode.Include
    private UUID id;

    @NotBlank
    private String name;

    @NotNull
    private String description;

    private LocalDateTime creationDate;

    private LocalDateTime dueDate;

    private LocalDateTime completionDate;

    @NotNull
    private Duration estimatedTime;

    @PositiveOrZero
    private Integer transfers;

    public void doDefault() {
        this.id = UUID.randomUUID();
        this.creationDate = LocalDateTime.now();
        if (this.transfers == null) {
            this.transfers = 0;
        }
    }
}
