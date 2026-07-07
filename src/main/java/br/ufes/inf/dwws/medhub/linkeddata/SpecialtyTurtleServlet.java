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

@WebServlet("/rdf/specialties/*")
public class SpecialtyTurtleServlet extends HttpServlet {

    @EJB
    private AppointmentDAO appointmentDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/turtle");
        response.setCharacterEncoding("UTF-8");

        List<Appointment> appointments = appointmentDAO.retrieveAll();
        Map<String, Appointment> specialties = new LinkedHashMap<>();

        for (Appointment a : appointments) {
            if (a.getSpecialty() != null && !a.getSpecialty().isBlank()) {
                specialties.putIfAbsent(LinkedDataUtil.slug(a.getSpecialty()), a);
            }
        }

        String path = request.getPathInfo();
        StringBuilder ttl = new StringBuilder(TurtleUtil.prefixes());

        if (path != null && path.length() > 1) {
            Appointment a = specialties.get(path.substring(1));

            if (a == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            ttl.append(toTurtle(request, a));
        } else {
            for (Appointment a : specialties.values()) {
                ttl.append(toTurtle(request, a)).append("\n");
            }
        }

        response.getWriter().print(ttl);
    }

    private String toTurtle(HttpServletRequest request, Appointment a) {
        String base = LinkedDataUtil.baseUrl(request.getRequestURL());
        String specialtyUrl = base + "/api/specialties/" + LinkedDataUtil.slug(a.getSpecialty());

        StringBuilder ttl = new StringBuilder();

        ttl.append("<").append(specialtyUrl).append("> ")
                .append("a schema:MedicalSpecialty ;\n")
                .append("    schema:name ").append(TurtleUtil.literal(a.getSpecialty())).append(" ;\n")
                .append("    schema:description ")
                .append(TurtleUtil.literal(LinkedDataUtil.defaultValue(a.getSpecialtyDescription())));

        if (a.getSpecialtyUri() != null && !a.getSpecialtyUri().isBlank()) {
            ttl.append(" ;\n")
               .append("    schema:sameAs <").append(a.getSpecialtyUri()).append("> .\n");
        } else {
            ttl.append(" .\n");
        }

        return ttl.toString();
    }
}