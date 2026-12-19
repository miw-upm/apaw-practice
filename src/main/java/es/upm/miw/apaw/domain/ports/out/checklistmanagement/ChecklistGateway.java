package es.upm.miw.apaw.domain.ports.out.checklistmanagement;

import es.upm.miw.apaw.domain.model.checklistmanagement.Checklist;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistFindCriteria;
import es.upm.miw.apaw.domain.model.checklistmanagement.ChecklistProgressReport;

import java.util.List;

public interface ChecklistGateway {
    Checklist create(Checklist checklist);

    List<Checklist> find(ChecklistFindCriteria criteria);

    List<ChecklistProgressReport> findProgressReport();
}
