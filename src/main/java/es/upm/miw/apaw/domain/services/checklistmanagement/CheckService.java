package es.upm.miw.apaw.domain.services.checklistmanagement;

import es.upm.miw.apaw.domain.exceptions.ConflictException;
import es.upm.miw.apaw.domain.exceptions.NotFoundException;
import es.upm.miw.apaw.domain.model.checklistmanagement.Check;
import es.upm.miw.apaw.domain.model.checklistmanagement.CheckPatch;
import es.upm.miw.apaw.domain.ports.out.checklistmanagement.CheckGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CheckService {

    private final CheckGateway checkGateway;

    public Check create(Check check) {
        this.assertNameAvailable(check.getName());
        check.doDefault();
        return this.checkGateway.save(check);
    }

    public Check read(UUID id) {
        return this.checkGateway.read(id)
                .orElseThrow(() -> new NotFoundException("Check id not found: " + id));
    }

    @Transactional
    public Check update(UUID id, Check check) {
        Check stored = this.read(id);
        if (!stored.getName().equals(check.getName())) {
            this.assertNameAvailable(check.getName());
        }
        stored.setName(check.getName());
        stored.setDescription(check.getDescription());
        stored.setEstimatedTime(check.getEstimatedTime());
        stored.setDueDate(check.getDueDate());
        stored.setCompletionDate(check.getCompletionDate());
        return this.checkGateway.save(stored);
    }

    @Transactional
    public void delete(UUID id) {
        if (this.checkGateway.isReferenced(id)) {
            throw new ConflictException("Check is referenced by a checklist: " + id);
        }
        this.checkGateway.delete(id);
    }

    public List<Check> findAll() {
        return this.checkGateway.findAll();
    }

    @Transactional
    public Check patch(UUID id, CheckPatch patch) {
        Check stored = this.read(id);
        String previousName = stored.getName();
        patch.applyTo(stored);
        if (!previousName.equals(stored.getName())) {
            this.assertNameAvailable(stored.getName());
        }
        return this.checkGateway.save(stored);
    }

    private void assertNameAvailable(String name) {
        if (this.checkGateway.existsByName(name)) {
            throw new ConflictException("Check name already exists: " + name);
        }
    }
}
