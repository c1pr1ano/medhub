package br.ufes.inf.dwws.medhub.appointment.controller;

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

@WebServlet("/api/appointments")
public class AppointmentLinkedDataServlet extends HttpServlet {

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
        json.append("  \"@context\": \"https://schema.org\",\n");
        json.append("  \"@type\": \"ItemList\",\n");
        json.append("  \"name\": \"MedHub - Consultas Agendadas\",\n");
        json.append("  \"itemListElement\": [\n");

        for (int i = 0; i < appointments.size(); i++) {
            Appointment a = appointments.get(i);
            json.append("    {\n");
            json.append("      \"@type\": \"MedicalAppointment\",\n");
            json.append("      \"@id\": \"").append(
                request.getRequestURL()).append("/").append(a.getId()).append("\",\n");
            json.append("      \"identifier\": \"").append(a.getId()).append("\",\n");
            json.append("      \"patient\": {\n");
            json.append("        \"@type\": \"Patient\",\n");
            json.append("        \"name\": \"").append(
                escapeJson(a.getPatient().getName())).append("\"\n");
            json.append("      },\n");
            json.append("      \"physician\": {\n");
            json.append("        \"@type\": \"Physician\",\n");
            json.append("        \"name\": \"").append(
                escapeJson(a.getDoctorName())).append("\",\n");
            json.append("        \"identifier\": \"CRM ").append(
                escapeJson(a.getDoctorCrm())).append("\"\n");
            json.append("      },\n");
            json.append("      \"appointmentDate\": \"").append(a.getDateTime()).append("\",\n");
            json.append("      \"appointmentStatus\": \"").append(a.getStatus()).append("\"\n");
            json.append("    }");
            if (i < appointments.size() - 1) json.append(",");
            json.append("\n");
        }

        json.append("  ]\n");
        json.append("}");

        PrintWriter out = response.getWriter();
        out.print(json.toString());
        out.flush();
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}