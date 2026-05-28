package br.ufes.inf.dwws.medhub.patient.persistence;

import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.dwws.medhub.patient.domain.Patient_;
import br.ufes.inf.labes.jbutler.ejb.persistence.BaseJPADAO;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.MultiplePersistentObjectsFoundException;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.PersistentObjectNotFoundException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

@Stateless
public class PatientJPADAO extends BaseJPADAO<Patient> implements PatientDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }

    @Override
    public Patient retrieveByCpf(String cpf)
            throws PersistentObjectNotFoundException, MultiplePersistentObjectsFoundException {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Patient> cq = cb.createQuery(Patient.class);
        Root<Patient> root = cq.from(Patient.class);
        cq.where(cb.equal(root.get(Patient_.cpf), cpf));
        return executeSingleResultQuery(cq, cpf);
    }
}
