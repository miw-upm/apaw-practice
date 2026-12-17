package es.upm.miw.apaw.domain.ports.out.checklistmanagement;

import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;

public interface ChecklistGateway {
    Checklist create(Checklist checklist);
}
