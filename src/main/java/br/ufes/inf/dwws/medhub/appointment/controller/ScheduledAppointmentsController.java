package br.ufes.inf.dwws.medhub.appointment.controller;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.dwws.medhub.appointment.persistence.AppointmentDAO;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.util.List;

@Named
@RequestScoped
public class ScheduledAppointmentsController {

    @EJB
    private AppointmentDAO appointmentDAO;

    private List<Appointment> appointments;

    @PostConstruct
    public void init() {
        appointments = appointmentDAO.retrieveAll();
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}