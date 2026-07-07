package br.ufes.inf.dwws.medhub.linkeddata;

import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.dwws.medhub.patient.persistence.PatientDAO;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/patients/*")
public class PatientLinkedDataServlet extends HttpServlet {

    @EJB
    private PatientDAO patientDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/ld+json");
        response.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if (path != null && path.length() > 1) {
            Long id = Long.valueOf(path.substring(1));
            Patient patient = patientDAO.retrieveById(id);

            if (patient == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            response.getWriter().print(toJsonLd(request, patient));
            return;
        }

        List<Patient> patients = patientDAO.retrieveAll();

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"@context\": \"https://schema.org\",\n");
        json.append("  \"@type\": \"ItemList\",\n");
        json.append("  \"name\": \"MedHub - Pacientes\",\n");
        json.append("  \"itemListElement\": [\n");

        for (int i = 0; i < patients.size(); i++) {
            json.append("    ").append(toJsonLd(request, patients.get(i)));
            if (i < patients.size() - 1) json.append(",");
            json.append("\n");
        }

        json.append("  ]\n");
        json.append("}");

        response.getWriter().print(json);
    }

    private String toJsonLd(HttpServletRequest request, Patient p) {
        String base = LinkedDataUtil.baseUrl(request.getRequestURL());
        String patientUrl = base + "/api/patients/" + p.getId();

        return """
            {
                  "@context": "https://schema.org",
                  "@id": "%s",
                  "@type": "Patient",
                  "identifier": "%s",
                  "name": "%s",
                  "email": "%s",
                  "birthDate": "%s",
                  "telephone": "%s",
                  "address": {
                    "@type": "PostalAddress",
                    "streetAddress": "%s",
                    "addressLocality": "%s",
                    "addressRegion": "%s",
                    "postalCode": "%s"
                  }
                }"""
                .formatted(
                        patientUrl,
                        p.getId(),
                        LinkedDataUtil.escapeJson(p.getName()),
                        LinkedDataUtil.escapeJson(p.getEmail()),
                        p.getBirthDate(),
                        LinkedDataUtil.escapeJson(p.getPhone()),
                        LinkedDataUtil.escapeJson(p.getStreet()),
                        LinkedDataUtil.escapeJson(p.getCity()),
                        LinkedDataUtil.escapeJson(p.getState()),
                        LinkedDataUtil.escapeJson(p.getCep())
                );
    }
}