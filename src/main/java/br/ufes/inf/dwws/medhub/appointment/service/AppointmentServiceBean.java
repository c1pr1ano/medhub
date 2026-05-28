package br.ufes.inf.dwws.medhub.appointment.service;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.dwws.medhub.appointment.domain.AppointmentStatus;
import br.ufes.inf.dwws.medhub.appointment.persistence.AppointmentDAO;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

@Stateless
@RolesAllowed({"ADMIN", "ATTENDANT", "MANAGER"})
public class AppointmentServiceBean implements AppointmentService {

    @EJB
    private AppointmentDAO appointmentDAO;

    @Override
    public void schedule(Appointment appointment) {
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentDAO.save(appointment);
    }
}
