package es.upm.miw.apaw.adapters.in.checklistmanagement;

import es.upm.miw.apaw.domain.model.checklistmanagement.Check;
import es.upm.miw.apaw.domain.model.checklistmanagement.CheckPatch;
import es.upm.miw.apaw.domain.services.checklistmanagement.CheckService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(CheckResource.CHECKS)
@RequiredArgsConstructor
public class CheckResource {

    public static final String CHECKS = "/checks";
    public static final String ID = "/{id}";

    private final CheckService checkService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Check create(@Valid @RequestBody Check check) {
        return this.checkService.create(check);
    }

    @GetMapping(ID)
    public Check read(@PathVariable UUID id) {
        return this.checkService.read(id);
    }

    @PutMapping(ID)
    public Check update(@PathVariable UUID id, @Valid @RequestBody Check check) {
        return this.checkService.update(id, check);
    }

    @DeleteMapping(ID)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        this.checkService.delete(id);
    }

    @GetMapping
    public List<Check> findAll() {
        return this.checkService.findAll();
    }

    @PatchMapping(ID)
    public Check patch(@PathVariable UUID id, @Valid @RequestBody CheckPatch patch) {
        return this.checkService.patch(id, patch);
    }
}
