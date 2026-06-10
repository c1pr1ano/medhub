package br.ufes.medhub.application;


import javax.ejb.EJB;
import javax.ejb.Stateless;

@Stateless
public class DoctorServiceBean
        extends DoctorService
             implements DoctorService
 {

        @EJB
        private DoctorDAO doctorDAO;


        @Override
        public Doctor  findByCrm(
            final   crm : String
        ) {
        return null;
        }
        @Override
        public List  findBySpecialty(
            final   specialty : Specialty
        ) {
        return null;
        }




}
