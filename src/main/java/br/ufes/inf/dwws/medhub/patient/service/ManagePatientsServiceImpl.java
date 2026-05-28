package br.ufes.inf.dwws.medhub.patient.service;

import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.dwws.medhub.patient.persistence.PatientDAO;
import br.ufes.inf.labes.jbutler.ejb.application.CrudServiceImpl;
import br.ufes.inf.labes.jbutler.ejb.application.validation.CrudException;
import br.ufes.inf.labes.jbutler.ejb.persistence.BaseDAO;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.MultiplePersistentObjectsFoundException;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.PersistentObjectNotFoundException;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

@Stateless
@RolesAllowed({"ADMIN", "ATTENDANT", "MANAGER"})
public class ManagePatientsServiceImpl extends CrudServiceImpl<Patient>
        implements ManagePatientsService {

    @Override
    public void authorize() { }

    @EJB
    private PatientDAO patientDAO;

    @Override
    public BaseDAO<Patient> getDAO() {
        return patientDAO;
    }

    @Override
    public void validateCreate(Patient entity) throws CrudException {
        // Regra: não pode haver dois pacientes com o mesmo CPF.
        try {
            patientDAO.retrieveByCpf(entity.getCpf());
        } catch (PersistentObjectNotFoundException e) {
            // OK — CPF disponível.
            return;
        } catch (MultiplePersistentObjectsFoundException e) {
            // Não deveria acontecer, cai na validação abaixo.
        }
        CrudException ex = addFieldValidationError(null,
                "Já existe um paciente com o CPF: " + entity.getCpf(),
                "cpfField", "managePatients.error.existingCpf");
        throw ex;
    }

    @Override
    public void validateUpdate(Patient entity) throws CrudException {
        // Regra: não pode atualizar para um CPF já usado por outro paciente.
        try {
            Patient found = patientDAO.retrieveByCpf(entity.getCpf());
            if (!found.getId().equals(entity.getId())) {
                CrudException ex = addFieldValidationError(null,
                        "Já existe um paciente com o CPF: " + entity.getCpf(),
                        "cpfField", "managePatients.error.existingCpf");
                throw ex;
            }
        } catch (PersistentObjectNotFoundException e) {
            // OK — CPF disponível.
        } catch (MultiplePersistentObjectsFoundException e) {
            CrudException ex = addFieldValidationError(null,
                    "Já existe um paciente com o CPF: " + entity.getCpf(),
                    "cpfField", "managePatients.error.existingCpf");
            throw ex;
        }
    }
}
