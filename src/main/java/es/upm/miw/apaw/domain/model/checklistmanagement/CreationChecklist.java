package es.upm.miw.apaw.domain.model.checklistmanagement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreationChecklist {

    @NotBlank
    private String title;

    @NotNull
    private String description;

    private Boolean archived;

    @NotNull
    private UUID authorId;

    private List<@NotNull UUID> checkIds;
}
