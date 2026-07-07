package br.ufes.inf.dwws.medhub.linkeddata;

import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.dwws.medhub.patient.persistence.PatientDAO;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/rdf/patients/*")
public class PatientTurtleServlet extends HttpServlet {

    @EJB
    private PatientDAO patientDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/turtle");
        response.setCharacterEncoding("UTF-8");

        StringBuilder ttl = new StringBuilder(TurtleUtil.prefixes());
        String path = request.getPathInfo();

        if (path != null && path.length() > 1) {
            Long id = Long.valueOf(path.substring(1));
            Patient p = patientDAO.retrieveById(id);

            if (p == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            ttl.append(toTurtle(request, p));
        } else {
            List<Patient> patients = patientDAO.retrieveAll();

            for (Patient p : patients) {
                ttl.append(toTurtle(request, p)).append("\n");
            }
        }

        response.getWriter().print(ttl);
    }

    private String toTurtle(HttpServletRequest request, Patient p) {
        String base = LinkedDataUtil.baseUrl(request.getRequestURL());
        String patientUrl = base + "/api/patients/" + p.getId();

        return """
            <%s> a schema:Patient ;
                schema:identifier %s ;
                schema:name %s ;
                schema:email %s ;
                schema:birthDate %s ;
                schema:telephone %s .
            
            """.formatted(
                patientUrl,
                TurtleUtil.literal(String.valueOf(p.getId())),
                TurtleUtil.literal(p.getName()),
                TurtleUtil.literal(p.getEmail()),
                TurtleUtil.literal(String.valueOf(p.getBirthDate())),
                TurtleUtil.literal(p.getPhone())
        );
    }
}