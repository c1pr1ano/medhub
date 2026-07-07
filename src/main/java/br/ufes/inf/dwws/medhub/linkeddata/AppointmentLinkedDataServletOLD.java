package br.ufes.inf.dwws.medhub.linkeddata;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.dwws.medhub.appointment.persistence.AppointmentDAO;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

//@WebServlet("/api/appointments")
public class AppointmentLinkedDataServletOLD extends HttpServlet {

    @EJB
    private AppointmentDAO appointmentDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/ld+json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        List<Appointment> appointments = appointmentDAO.retrieveAll();

        StringBuilder json = new StringBuilder();

        json.append("{\n");
        json.append("  \"@context\": {\n");
        json.append("    \"schema\": \"https://schema.org/\",\n");
        json.append("    \"medhub\": \"http://localhost:8080/medhub/resource/\"\n");
        json.append("  },\n");
        json.append("  \"@type\": \"schema:ItemList\",\n");
        json.append("  \"name\": \"MedHub - Consultas Agendadas\",\n");
        json.append("  \"itemListElement\": [\n");

        for (int i = 0; i < appointments.size(); i++) {
            Appointment a = appointments.get(i);

            String appointmentUri = request.getRequestURL() + "/" + a.getId();

            json.append("    {\n");
            json.append("      \"@type\": \"schema:Event\",\n");
            json.append("      \"@id\": \"").append(appointmentUri).append("\",\n");
            json.append("      \"identifier\": \"").append(a.getId()).append("\",\n");
            json.append("      \"name\": \"Consulta médica - ").append(escapeJson(a.getSpecialty())).append("\",\n");
            json.append("      \"startDate\": \"").append(a.getDateTime()).append("\",\n");
            json.append("      \"eventStatus\": \"").append(escapeJson(String.valueOf(a.getStatus()))).append("\",\n");

            json.append("      \"attendee\": {\n");
            json.append("        \"@type\": \"schema:Patient\",\n");
            json.append("        \"name\": \"").append(escapeJson(a.getPatient().getName())).append("\"\n");
            json.append("      },\n");

            json.append("      \"performer\": {\n");
            json.append("        \"@type\": \"schema:Physician\",\n");
            json.append("        \"name\": \"").append(escapeJson(a.getDoctorName())).append("\",\n");
            json.append("        \"identifier\": \"CRM ").append(escapeJson(a.getDoctorCrm())).append("\"\n");
            json.append("      },\n");

            json.append("      \"medicalSpecialty\": {\n");
            json.append("        \"@type\": \"schema:MedicalSpecialty\",\n");
            json.append("        \"name\": \"").append(escapeJson(a.getSpecialty())).append("\",\n");
            json.append("        \"description\": \"").append(escapeJson(defaultValue(a.getSpecialtyDescription()))).append("\"");

            if (a.getSpecialtyUri() != null && !a.getSpecialtyUri().isBlank()) {
                json.append(",\n");
                json.append("        \"sameAs\": \"").append(escapeJson(a.getSpecialtyUri())).append("\"\n");
            } else {
                json.append("\n");
            }

            json.append("      },\n");

            json.append("      \"location\": {\n");
            json.append("        \"@type\": \"schema:MedicalClinic\",\n");
            json.append("        \"name\": \"Clínica MedHub\",\n");
            json.append("        \"url\": \"http://localhost:8080/medhub\"\n");
            json.append("      },\n");

            json.append("      \"organizer\": {\n");
            json.append("        \"@type\": \"schema:Organization\",\n");
            json.append("        \"name\": \"Convênio Particular\"\n");
            json.append("      }\n");

            json.append("    }");

            if (i < appointments.size() - 1) {
                json.append(",");
            }

            json.append("\n");
        }

        json.append("  ]\n");
        json.append("}");

        PrintWriter out = response.getWriter();
        out.print(json.toString());
        out.flush();
    }

    private String defaultValue(String value) {
        if (value == null || value.isBlank()) {
            return "--";
        }
        return value;
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}