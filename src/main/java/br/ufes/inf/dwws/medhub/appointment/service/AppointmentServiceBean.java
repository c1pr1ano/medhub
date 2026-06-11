package br.ufes.inf.dwws.medhub.appointment.service;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.dwws.medhub.appointment.domain.AppointmentStatus;
import br.ufes.inf.dwws.medhub.appointment.persistence.AppointmentDAO;
import br.ufes.inf.dwws.medhub.core.service.EmailService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

@Stateless
@RolesAllowed({"ADMIN", "ATTENDANT", "MANAGER"})
public class AppointmentServiceBean implements AppointmentService {

    @EJB
    private AppointmentDAO appointmentDAO;

    @EJB
    private EmailService emailService;

    @Override
    public void schedule(Appointment appointment) {
        System.out.println(">>> Entrou no schedule");

        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentDAO.save(appointment);

        System.out.println(">>> Agendamento salvo");
        System.out.println(">>> Email do paciente: " + appointment.getPatient().getEmail());

        emailService.sendAppointmentConfirmation(appointment);

        System.out.println(">>> Chamou envio de e-mail");
    }
}