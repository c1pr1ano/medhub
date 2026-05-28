package br.ufes.inf.dwws.medhub.appointment.domain;

import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.labes.jbutler.ejb.persistence.PersistentObjectSupport;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "Appointments")
public class Appointment extends PersistentObjectSupport {

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(nullable = false)
    private Patient patient;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false)
    private String doctorName;

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false)
    private String doctorCrm;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime dateTime;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    @Column(length = 500)
    private String notes;

    public Appointment() {}

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDoctorCrm() { return doctorCrm; }
    public void setDoctorCrm(String doctorCrm) { this.doctorCrm = doctorCrm; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return patient + " - Dr(a). " + doctorName + " em " + dateTime;
    }
}
