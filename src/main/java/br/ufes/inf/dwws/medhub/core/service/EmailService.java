package br.ufes.inf.dwws.medhub.core.service;

import br.ufes.inf.dwws.medhub.appointment.domain.Appointment;
import jakarta.ejb.Stateless;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.time.format.DateTimeFormatter;
import java.util.Properties;

@Stateless
public class EmailService {

    private static final String EMAIL_FROM = System.getenv("MEDHUB_EMAIL"); //adicione o email aqui
    private static final String EMAIL_PASSWORD = System.getenv("MEDHUB_EMAIL_PASSWORD"); //adicione a senha aqui

    public void sendAppointmentConfirmation(Appointment appointment) {
        System.out.println(">>> Entrou no EmailService");
        
        if (EMAIL_FROM == null || EMAIL_FROM.isBlank() || EMAIL_PASSWORD == null || EMAIL_PASSWORD.isBlank()) {
            return;
        }
        
        try {
            if (appointment.getPatient() == null || appointment.getPatient().getEmail() == null) {
                System.out.println(">>> Paciente sem e-mail.");
                System.out.println(">>> Não será enviado e-mail de confirmação.");
                return;
            }
            System.out.println(">>> Email do paciente: " + appointment.getPatient().getEmail());

            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "465");
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(EMAIL_FROM, EMAIL_PASSWORD);
                }
            });

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            String patientName = appointment.getPatient().getName();
            String patientEmail = appointment.getPatient().getEmail();
            String appointmentDateTime = appointment.getDateTime().format(formatter);

            String notes = appointment.getNotes() == null || appointment.getNotes().isBlank()
                    ? "Nenhuma observação informada."
                    : appointment.getNotes();

            String html = """
                    <!DOCTYPE html>
                    <html>
                    <body style="margin:0; padding:0; font-family: Arial, sans-serif; background-color:#f4f6f8;">
                        <div style="max-width:600px; margin:30px auto; background-color:#ffffff; border-radius:8px; overflow:hidden; border:1px solid #ddd;">

                            <div style="background-color:#1f6feb; color:#ffffff; padding:20px; text-align:center;">
                                <h1 style="margin:0; font-size:26px;">MedHub</h1>
                                <p style="margin:5px 0 0 0; font-size:14px;">Confirmação de Agendamento</p>
                            </div>

                            <div style="padding:25px;">
                                <p style="font-size:16px;">Olá, <strong>%s</strong>!</p>

                                <p style="font-size:15px; color:#333;">
                                    Sua consulta foi agendada com sucesso. Confira abaixo os dados do atendimento:
                                </p>

                                <div style="background-color:#f8fafc; border:1px solid #e5e7eb; border-radius:8px; padding:18px; margin-top:20px;">
                                    <p><strong>Paciente:</strong> %s</p>
                                    <p><strong>Médico(a):</strong> Dr(a). %s</p>
                                    <p><strong>CRM:</strong> %s</p>
                                    <p><strong>Data e horário:</strong> %s</p>
                                    <p><strong>Observações:</strong> %s</p>
                                </div>

                                <p style="font-size:14px; color:#555; margin-top:25px;">
                                    Caso não possa comparecer, entre em contato com a clínica para cancelar ou reagendar sua consulta.
                                </p>

                                <p style="font-size:14px; color:#555;">
                                    Atenciosamente,<br/>
                                    <strong>Equipe MedHub</strong>
                                </p>
                            </div>

                            <div style="background-color:#f1f5f9; padding:15px; text-align:center; font-size:12px; color:#64748b;">
                                Sistema de Gestão para Clínicas Médicas
                            </div>

                        </div>
                    </body>
                    </html>
                    """.formatted(
                    patientName,
                    patientName,
                    appointment.getDoctorName(),
                    appointment.getDoctorCrm(),
                    appointmentDateTime,
                    notes
            );

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_FROM));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(patientEmail));
            message.setSubject("Confirmação de Agendamento - MedHub");
            message.setContent(html, "text/html; charset=UTF-8");
            System.out.println(">>> Enviando e-mail...");

            Transport.send(message);
            System.out.println(">>> E-mail enviado com sucesso.");

        } catch (Exception e) {
            System.out.println(">>> ERRO AO ENVIAR E-MAIL");
            System.out.println(">>> Erro: " + e.getMessage());
            e.printStackTrace();
        }
    }
}