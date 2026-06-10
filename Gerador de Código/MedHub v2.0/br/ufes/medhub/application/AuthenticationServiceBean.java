package br.ufes.medhub.application;


import javax.ejb.EJB;
import javax.ejb.Stateless;

@Stateless
public class AuthenticationServiceBean
        extends AuthenticationService
             implements AuthenticationService
 {

        @EJB
        private UserDAO userDAO;


        @Override
        public User  authenticate(
            final   username : String, password : String
        ) {
        return null;
        }
        @Override
        public void  logout(
            final   user : User
        ) {
        return ;
        }




}
