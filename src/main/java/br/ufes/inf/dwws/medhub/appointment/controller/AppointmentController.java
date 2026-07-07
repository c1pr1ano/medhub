package br.ufes.inf.dwws.medhub.appointment.controller;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.dwws.medhub.appointment.service.AppointmentService;
import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.dwws.medhub.patient.persistence.PatientDAO;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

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
        appointment.setSpecialty(specialty);
        appointment.setSpecialtyDescription(specialtyDescription);
        appointment.setSpecialtyUri(specialtyUris.get(specialty));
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
        specialty = null;
        specialtyDescription = null;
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

    private List<String> specialties;
    private Map<String, String> specialtyDescriptions = new HashMap<>();
    private Map<String, String> specialtyUris = new HashMap<>();

    @PostConstruct
    public void init() {
        specialties = buscarEspecialidadesWikidata();
    }

    public List<String> getSpecialties() {
        return specialties;
    }

    public void onSpecialtySelect() {
        if (specialty == null || specialty.isBlank()) {
            specialtyDescription = "--";
            return;
        }

        specialtyDescription = specialtyDescriptions.getOrDefault(specialty, "--");

        if (specialtyDescription == null || specialtyDescription.isBlank()) {
            specialtyDescription = "--";
        }
    }

    private String capitalizeWords(String texto) {

        if (texto == null || texto.isBlank()) {
            return texto;
        }

        List<String> minusculas = List.of(
                "da", "de", "do", "das", "dos",
                "e", "em", "na", "no", "nas", "nos",
                "para", "por", "com", "a", "o", "as", "os"
        );

        StringBuilder resultado = new StringBuilder();

        String[] palavras = texto.toLowerCase().split("\\s+");

        for (int i = 0; i < palavras.length; i++) {

            String palavra = palavras[i];

            // A primeira palavra sempre começa com maiúscula
            if (i == 0 || !minusculas.contains(palavra)) {
                palavra = Character.toUpperCase(palavra.charAt(0))
                        + palavra.substring(1);
            }

            resultado.append(palavra);

            if (i < palavras.length - 1) {
                resultado.append(" ");
            }
        }

        return resultado.toString();
    }

    private String capitalizeFirstLetter(String texto) {

        if (texto == null || texto.isBlank()) {
            return "--";
        }

        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    private List<String> buscarEspecialidadesWikidata() {
        List<String> resultado = new ArrayList<>();

        try {
            String sparql = """
                SELECT ?item ?itemLabel ?desc WHERE {
                    ?item wdt:P31 wd:Q930752.
                    ?item rdfs:label ?itemLabel.
                    OPTIONAL { ?item schema:description ?desc. FILTER(LANG(?desc) = "pt") }
                    FILTER(LANG(?itemLabel) = "pt")
                } LIMIT 100
                """;

            String url = "https://query.wikidata.org/sparql?query="
                    + URLEncoder.encode(sparql, StandardCharsets.UTF_8)
                    + "&format=json";

            HttpURLConnection conn = (HttpURLConnection) URI.create(url).toURL().openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/sparql-results+json");
            conn.setRequestProperty("User-Agent", "MedHub/1.0");

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {

                JsonObject json = JsonParser.parseReader(br).getAsJsonObject();

                JsonArray bindings = json
                        .getAsJsonObject("results")
                        .getAsJsonArray("bindings");

                for (int i = 0; i < bindings.size(); i++) {
                    JsonObject binding = bindings.get(i).getAsJsonObject();

                if (binding.has("itemLabel")) {

                    // Nome da especialidade
                    String label = binding
                            .getAsJsonObject("itemLabel")
                            .get("value")
                            .getAsString();

                    label = capitalizeWords(label);

                    String uri = binding
                            .getAsJsonObject("item")
                            .get("value")
                            .getAsString();

                    // Descrição da especialidade
                    String desc = "--";

                    if (binding.has("desc")) {
                        desc = binding
                                .getAsJsonObject("desc")
                                .get("value")
                                .getAsString();

                        desc = capitalizeFirstLetter(desc);

                        if (desc == null || desc.isBlank()) {
                            desc = "--";
                        }
                    }

                    // Adiciona à lista e guarda a descrição
                    if (!resultado.contains(label)) {
                        resultado.add(label);

                        specialtyDescriptions.put(label, desc);

                        specialtyUris.put(label, uri);
                    }
                }
            }
            }

            resultado.sort(String.CASE_INSENSITIVE_ORDER);

        } catch (Exception e) {
            e.printStackTrace();

            resultado.add("Cardiologia");
            resultado.add("Dermatologia");
            resultado.add("Neurologia");
            resultado.add("Pediatria");
            resultado.add("Psiquiatria");
            resultado.add("Ginecologia");
            resultado.add("Ortopedia");
            resultado.add("Oftalmologia");
        }

        return resultado;
    }

    /*@PostConstruct
    public void init() {
        specialties = new ArrayList<>();

        specialties.add("Cardiologia");
        specialties.add("Dermatologia");
        specialties.add("Neurologia");
        specialties.add("Pediatria");
        specialties.add("Psiquiatria");
        specialties.add("Ginecologia");
        specialties.add("Ortopedia");
        specialties.add("Oftalmologia");
    }

    public List<String> getSpecialties() {
        return specialties;
    }*/
}
