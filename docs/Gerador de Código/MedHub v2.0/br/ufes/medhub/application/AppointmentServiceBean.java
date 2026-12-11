package br.ufes.medhub.application;


import javax.ejb.EJB;
import javax.ejb.Stateless;

@Stateless
public class AppointmentServiceBean
        extends AppointmentService
             implements AppointmentService
 {

        @EJB
        private AppointmentDAO appointmentDAO;


        @Override
        public List  findAvailableDoctors(
            final   dateTime : DateTime
        ) {
        return null;
        }
        @Override
        public Boolean  checkAvailability(
            final   doctor : Doctor, dateTime : DateTime
        ) {
        return null;
        }
        @Override
        public void  schedule(
            final   appointment : Appointment
        ) {
        return ;
        }
        @Override
        public void  cancel(
            final   appointment : Appointment
        ) {
        return ;
        }




}
