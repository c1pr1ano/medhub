package br.ufes.inf.dwws.medhub.patient.persistence;

import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.labes.jbutler.ejb.persistence.BaseDAO;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.MultiplePersistentObjectsFoundException;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.PersistentObjectNotFoundException;
import jakarta.ejb.Local;

@Local
public interface PatientDAO extends BaseDAO<Patient> {
    Patient retrieveByCpf(String cpf)
            throws PersistentObjectNotFoundException, MultiplePersistentObjectsFoundException;
}
