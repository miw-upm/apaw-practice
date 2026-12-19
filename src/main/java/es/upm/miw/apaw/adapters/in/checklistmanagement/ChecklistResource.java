package es.upm.miw.apaw.adapters.in.checklistmanagement;

import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistFindCriteria;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistProgressReport;
import es.upm.miw.apaw.domain.model.checklistmanagement.CreationChecklist;
import es.upm.miw.apaw.domain.services.checklistmanagement.ChecklistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ChecklistResource.CHECKLISTS)
@RequiredArgsConstructor
public class ChecklistResource {

    public static final String CHECKLISTS = "/checklists";
    public static final String REPORT = "/report";

    private final ChecklistService checklistService;

    @GetMapping
    public List<Checklist> find(@ModelAttribute ChecklistFindCriteria criteria) {
        return this.checklistService.find(criteria);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Checklist create(@Valid @RequestBody CreationChecklist creation) {
        return this.checklistService.create(creation);
    }

    @GetMapping(REPORT)
    public List<ChecklistProgressReport> findProgressReport() {
        return this.checklistService.findProgressReport();
    }
}
