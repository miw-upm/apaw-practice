package es.upm.miw.apaw.adapters.in.checklistmanagement;

import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.CreationChecklist;
import es.upm.miw.apaw.domain.services.checklistmanagement.ChecklistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ChecklistResource.CHECKLISTS)
@RequiredArgsConstructor
public class ChecklistResource {

    public static final String CHECKLISTS = "/checklists";

    private final ChecklistService checklistService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Checklist create(@Valid @RequestBody CreationChecklist creation) {
        return this.checklistService.create(creation);
    }
}
