package br.ufes.inf.dwws.medhub.appointment.persistence;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.labes.jbutler.ejb.persistence.BaseJPADAO;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class AppointmentJPADAO extends BaseJPADAO<Appointment> implements AppointmentDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }
}
