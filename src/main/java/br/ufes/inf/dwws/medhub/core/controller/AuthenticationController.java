package br.ufes.inf.dwws.medhub.core.controller;

import br.ufes.inf.dwws.medhub.core.domain.User;
import br.ufes.inf.dwws.medhub.core.persistence.UserDAO;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.MultiplePersistentObjectsFoundException;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.PersistentObjectNotFoundException;
import com.github.adminfaces.template.session.AdminSession;
import jakarta.annotation.security.PermitAll;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.enterprise.inject.Specializes;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named
@SessionScoped
@Specializes
@PermitAll
public class AuthenticationController extends AdminSession implements Serializable {

    private static final Logger logger =
        Logger.getLogger(AuthenticationController.class.getCanonicalName());

    private String username;
    private String password;
    private User currentUser;

    @Inject
    private SecurityContext securityContext;

    @EJB
    private UserDAO userDAO;

    public String login() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        HttpServletRequest request = (HttpServletRequest)
            facesContext.getExternalContext().getRequest();
        HttpServletResponse response = (HttpServletResponse)
            facesContext.getExternalContext().getResponse();

        AuthenticationParameters params = AuthenticationParameters.withParams()
            .credential(new UsernamePasswordCredential(username, password));

        switch (securityContext.authenticate(request, response, params)) {
            case SUCCESS:
                try {
                    currentUser = userDAO.retrieveByUsername(username);
                    logger.log(Level.INFO, "Login bem-sucedido: {0}", username);
                    return "/index.xhtml?faces-redirect=true";
                } catch (PersistentObjectNotFoundException | 
                         MultiplePersistentObjectsFoundException e) {
                    logger.log(Level.WARNING, "Usuário não encontrado após login: {0}", username);
                    return null;
                }
            case SEND_FAILURE:
            case NOT_DONE:
            default:
                logger.log(Level.WARNING, "Falha no login para: {0}", username);
                facesContext.getExternalContext().getFlash().setKeepMessages(true);
                return null;
        }
    }

    public void logout() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        HttpServletRequest request = (HttpServletRequest)
            facesContext.getExternalContext().getRequest();
        try {
            currentUser = null;
            request.logout();
            facesContext.getExternalContext().invalidateSession();
            facesContext.getExternalContext()
                .redirect(facesContext.getExternalContext().getRequestContextPath() 
                + "/login.xhtml");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro no logout", e);
        }
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public User getCurrentUser() { return currentUser; }

    @Override
    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
