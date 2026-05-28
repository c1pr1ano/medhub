package br.ufes.inf.dwws.medhub.appointment.service;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import jakarta.ejb.Local;

@Local
public interface AppointmentService {
    void schedule(Appointment appointment);
}
