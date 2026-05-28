package br.ufes.inf.dwws.medhub.appointment.persistence;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.labes.jbutler.ejb.persistence.BaseDAO;
import jakarta.ejb.Local;

@Local
public interface AppointmentDAO extends BaseDAO<Appointment> {
}
