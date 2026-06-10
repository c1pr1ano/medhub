package br.ufes.medhub.application;


import javax.ejb.EJB;
import javax.ejb.Stateless;

@Stateless
public class PatientServiceBean
        extends PatientService
             implements PatientService
 {

        @EJB
        private PatientDAO patientDAO;


        @Override
        public List  findAll(
) {
        return null;
        }
        @Override
        public Patient  findById(
            final   id : Long
        ) {
        return null;
        }
        @Override
        public Patient  findByCpf(
            final   cpf : String
        ) {
        return null;
        }
        @Override
        public void  save(
            final   patient : Patient
        ) {
        return ;
        }
        @Override
        public void  update(
            final   patient : Patient
        ) {
        return ;
        }
        @Override
        public void  delete(
            final   patient : Patient
        ) {
        return ;
        }




}
