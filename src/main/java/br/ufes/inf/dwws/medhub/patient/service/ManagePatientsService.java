package br.ufes.inf.dwws.medhub.patient.service;

import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.labes.jbutler.ejb.application.CrudService;
import jakarta.ejb.Local;

@Local
public interface ManagePatientsService extends CrudService<Patient> {
}
