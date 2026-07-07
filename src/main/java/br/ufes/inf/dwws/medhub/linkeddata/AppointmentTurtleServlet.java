package br.ufes.inf.dwws.medhub.linkeddata;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import br.ufes.inf.dwws.medhub.appointment.persistence.AppointmentDAO;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/rdf/appointments/*")
public class AppointmentTurtleServlet extends HttpServlet {

    @EJB
    private AppointmentDAO appointmentDAO;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/turtle");
        response.setCharacterEncoding("UTF-8");

        StringBuilder ttl = new StringBuilder(TurtleUtil.prefixes());
        String path = request.getPathInfo();

        if (path != null && path.length() > 1) {
            Long id = Long.valueOf(path.substring(1));
            Appointment a = appointmentDAO.retrieveById(id);

            if (a == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            ttl.append(toTurtle(request, a));
        } else {
            List<Appointment> appointments = appointmentDAO.retrieveAll();

            for (Appointment a : appointments) {
                ttl.append(toTurtle(request, a)).append("\n");
            }
        }

        response.getWriter().print(ttl);
    }

    private String toTurtle(HttpServletRequest request, Appointment a) {
        String base = LinkedDataUtil.baseUrl(request.getRequestURL());

        String appointmentUrl = base + "/api/appointments/" + a.getId();
        String patientUrl = base + "/api/patients/" + a.getPatient().getId();
        String specialtyUrl = base + "/api/specialties/" + LinkedDataUtil.slug(a.getSpecialty());

        return """
            <%s> a schema:Event ;
                schema:identifier %s ;
                schema:name %s ;
                schema:startDate %s ;
                schema:eventStatus %s ;
                schema:attendee <%s> ;
                schema:performer [
                    a schema:Physician ;
                    schema:name %s ;
                    schema:identifier %s
                ] ;
                schema:about <%s> ;
                schema:location [
                    a schema:MedicalClinic ;
                    schema:name "Clínica MedHub"
                ] ;
                schema:organizer [
                    a schema:Organization ;
                    schema:name "Convênio Particular"
                ] .
            
            """.formatted(
                appointmentUrl,
                TurtleUtil.literal(String.valueOf(a.getId())),
                TurtleUtil.literal("Consulta médica - " + LinkedDataUtil.defaultValue(a.getSpecialty())),
                TurtleUtil.literal(String.valueOf(a.getDateTime())),
                TurtleUtil.literal(String.valueOf(a.getStatus())),
                patientUrl,
                TurtleUtil.literal(a.getDoctorName()),
                TurtleUtil.literal("CRM " + a.getDoctorCrm()),
                specialtyUrl
        );
    }
}