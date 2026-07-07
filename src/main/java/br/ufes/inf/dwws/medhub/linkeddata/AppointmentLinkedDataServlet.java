package br.ufes.inf.dwws.medhub.linkeddata;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.dwws.medhub.appointment.persistence.AppointmentDAO;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/appointments/*")
public class AppointmentLinkedDataServlet extends HttpServlet {

    @EJB
    private AppointmentDAO appointmentDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/ld+json");
        response.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if (path != null && path.length() > 1) {
            Long id = Long.valueOf(path.substring(1));
            Appointment appointment = appointmentDAO.retrieveById(id);

            if (appointment == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            response.getWriter().print(toJsonLd(request, appointment));
            return;
        }

        List<Appointment> appointments = appointmentDAO.retrieveAll();

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"@context\": \"https://schema.org\",\n");
        json.append("  \"@type\": \"ItemList\",\n");
        json.append("  \"name\": \"MedHub - Consultas Agendadas\",\n");
        json.append("  \"itemListElement\": [\n");

        for (int i = 0; i < appointments.size(); i++) {
            json.append("    ").append(toJsonLd(request, appointments.get(i)));
            if (i < appointments.size() - 1) json.append(",");
            json.append("\n");
        }

        json.append("  ]\n");
        json.append("}");

        response.getWriter().print(json);
    }

    private String toJsonLd(HttpServletRequest request, Appointment a) {
        String base = LinkedDataUtil.baseUrl(request.getRequestURL());

        String appointmentUrl = base + "/api/appointments/" + a.getId();
        String patientUrl = base + "/api/patients/" + a.getPatient().getId();
        String specialtyUrl = base + "/api/specialties/" + LinkedDataUtil.slug(a.getSpecialty());

        return """
            {
                  "@context": "https://schema.org",
                  "@id": "%s",
                  "@type": "Event",
                  "identifier": "%s",
                  "name": "Consulta médica - %s",
                  "startDate": "%s",
                  "eventStatus": "%s",
                  "attendee": {
                    "@id": "%s",
                    "@type": "Patient",
                    "name": "%s"
                  },
                  "performer": {
                    "@type": "Physician",
                    "name": "%s",
                    "identifier": "CRM %s"
                  },
                  "about": {
                    "@id": "%s",
                    "@type": "MedicalSpecialty",
                    "name": "%s",
                    "sameAs": "%s"
                  },
                  "location": {
                    "@type": "MedicalClinic",
                    "name": "Clínica MedHub"
                  },
                  "organizer": {
                    "@type": "Organization",
                    "name": "Convênio Particular"
                  }
                }"""
                .formatted(
                        appointmentUrl,
                        a.getId(),
                        LinkedDataUtil.escapeJson(LinkedDataUtil.defaultValue(a.getSpecialty())),
                        a.getDateTime(),
                        a.getStatus(),
                        patientUrl,
                        LinkedDataUtil.escapeJson(a.getPatient().getName()),
                        LinkedDataUtil.escapeJson(a.getDoctorName()),
                        LinkedDataUtil.escapeJson(a.getDoctorCrm()),
                        specialtyUrl,
                        LinkedDataUtil.escapeJson(LinkedDataUtil.defaultValue(a.getSpecialty())),
                        LinkedDataUtil.escapeJson(LinkedDataUtil.defaultValue(a.getSpecialtyUri()))
                );
    }
}