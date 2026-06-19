package br.ufes.inf.dwws.medhub.appointment.controller;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.dwws.medhub.appointment.service.AppointmentService;
import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.dwws.medhub.patient.persistence.PatientDAO;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Named
@SessionScoped
public class AppointmentController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private AppointmentService appointmentService;

    @EJB
    private PatientDAO patientDAO;

    private Long selectedPatientId;
    private String doctorName;
    private String doctorCrm;
    private LocalDate date;
    private String time;
    private String notes;

    private List<Patient> patients;
    private Appointment lastAppointment;

    public String schedule() {
        if (selectedPatientId == null || doctorName == null || doctorName.isBlank()
            || doctorCrm == null || doctorCrm.isBlank() || date == null || time == null) {
            addMessage("Preencha todos os campos obrigatórios.");
            return null;
        }

        Patient patient = patientDAO.retrieveById(selectedPatientId);
        if (patient == null) {
            addMessage("Paciente não encontrado.");
            return null;
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctorName(doctorName.trim());
        appointment.setDoctorCrm(doctorCrm.trim());
        appointment.setDateTime(LocalDateTime.of(date, LocalTime.parse(time)));
        appointment.setNotes(notes);

        appointmentService.schedule(appointment);
        lastAppointment = appointment;

        clear();
        addMessage("Consulta agendada com sucesso!");
        return null;
    }

    public List<Patient> getPatients() {
        if (patients == null) {
            patients = patientDAO.retrieveAll();
        }
        return patients;
    }

    private void clear() {
        selectedPatientId = null;
        doctorName = null;
        doctorCrm = null;
        date = null;
        time = null;
        notes = null;
    }

    private void addMessage(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, msg, null));
    }

    public Long getSelectedPatientId() { return selectedPatientId; }
    public void setSelectedPatientId(Long selectedPatientId) { this.selectedPatientId = selectedPatientId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDoctorCrm() { return doctorCrm; }
    public void setDoctorCrm(String doctorCrm) { this.doctorCrm = doctorCrm; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<String> getAvailableTimes() {
        List<String> times = new ArrayList<>();
        times.add("08:00");
        times.add("08:30");
        times.add("09:00");
        times.add("09:30");
        times.add("10:00");
        times.add("10:30");
        times.add("11:00");
        times.add("11:30");
        times.add("13:00");
        times.add("13:30");
        times.add("14:00");
        times.add("14:30");
        times.add("15:00");
        times.add("15:30");
        times.add("16:00");
        times.add("16:30");
        times.add("17:00");
        return times;
    }

    public Appointment getLastAppointment() { return lastAppointment; }

    private String specialty;
    private String specialtyDescription;

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getSpecialtyDescription() { return specialtyDescription; }
    public void setSpecialtyDescription(String specialtyDescription) { 
        this.specialtyDescription = specialtyDescription; 
    }
}
