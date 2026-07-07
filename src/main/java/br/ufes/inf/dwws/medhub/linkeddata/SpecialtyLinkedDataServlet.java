package br.ufes.inf.dwws.medhub.linkeddata;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.dwws.medhub.appointment.persistence.AppointmentDAO;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/specialties/*")
public class SpecialtyLinkedDataServlet extends HttpServlet {

    @EJB
    private AppointmentDAO appointmentDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/ld+json");
        response.setCharacterEncoding("UTF-8");

        List<Appointment> appointments = appointmentDAO.retrieveAll();
        Map<String, Appointment> specialties = new LinkedHashMap<>();

        for (Appointment a : appointments) {
            if (a.getSpecialty() != null && !a.getSpecialty().isBlank()) {
                specialties.putIfAbsent(LinkedDataUtil.slug(a.getSpecialty()), a);
            }
        }

        String path = request.getPathInfo();

        if (path != null && path.length() > 1) {
            String slug = path.substring(1);
            Appointment a = specialties.get(slug);

            if (a == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            response.getWriter().print(toJsonLd(request, a));
            return;
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"@context\": \"https://schema.org\",\n");
        json.append("  \"@type\": \"ItemList\",\n");
        json.append("  \"name\": \"MedHub - Especialidades Médicas\",\n");
        json.append("  \"itemListElement\": [\n");

        int i = 0;
        for (Appointment a : specialties.values()) {
            json.append("    ").append(toJsonLd(request, a));
            if (i < specialties.size() - 1) json.append(",");
            json.append("\n");
            i++;
        }

        json.append("  ]\n");
        json.append("}");

        response.getWriter().print(json);
    }

    private String toJsonLd(HttpServletRequest request, Appointment a) {
        String base = LinkedDataUtil.baseUrl(request.getRequestURL());
        String specialtyUrl = base + "/api/specialties/" + LinkedDataUtil.slug(a.getSpecialty());

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("      \"@context\": \"https://schema.org\",\n");
        json.append("      \"@id\": \"").append(specialtyUrl).append("\",\n");
        json.append("      \"@type\": \"MedicalSpecialty\",\n");
        json.append("      \"name\": \"").append(LinkedDataUtil.escapeJson(a.getSpecialty())).append("\",\n");
        json.append("      \"description\": \"").append(LinkedDataUtil.escapeJson(LinkedDataUtil.defaultValue(a.getSpecialtyDescription()))).append("\"");

        if (a.getSpecialtyUri() != null && !a.getSpecialtyUri().isBlank()) {
            json.append(",\n");
            json.append("      \"sameAs\": \"").append(LinkedDataUtil.escapeJson(a.getSpecialtyUri())).append("\"\n");
        } else {
            json.append("\n");
        }

        json.append("    }");
        return json.toString();
    }
}