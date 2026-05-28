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
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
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

    private static final long serialVersionUID = 1L;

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
        HttpServletRequest request =
            (HttpServletRequest) facesContext.getExternalContext().getRequest();
        HttpServletResponse response =
            (HttpServletResponse) facesContext.getExternalContext().getResponse();

        AuthenticationParameters params = AuthenticationParameters.withParams()
            .credential(new UsernamePasswordCredential(username, password))
            .newAuthentication(true)
            .rememberMe(false);

        AuthenticationStatus status = securityContext.authenticate(request, response, params);

        if (status == AuthenticationStatus.SUCCESS || status == AuthenticationStatus.SEND_CONTINUE) {
            try {
                currentUser = userDAO.retrieveByUsername(username);
                logger.log(Level.INFO, "Login bem-sucedido: {0}", username);
                facesContext.responseComplete();
                facesContext.getExternalContext().redirect(
                    facesContext.getExternalContext().getRequestContextPath() + "/index.xhtml");
                return null;
            } catch (PersistentObjectNotFoundException | MultiplePersistentObjectsFoundException e) {
                addErrorMessage("Erro ao carregar dados do usuário.");
                return null;
            } catch (Exception e) {
                addErrorMessage("Erro ao redirecionar.");
                return null;
            }
        } else {
            logger.log(Level.WARNING, "Falha no login para: {0} — status: {1}",
                new Object[]{username, status});
            addErrorMessage("Usuário ou senha inválidos.");
            return null;
        }
    }

    public void logout() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        HttpServletRequest request =
            (HttpServletRequest) facesContext.getExternalContext().getRequest();
        try {
            currentUser = null;
            username = null;
            password = null;
            request.logout();
            facesContext.getExternalContext().invalidateSession();
            facesContext.getExternalContext().redirect(
                facesContext.getExternalContext().getRequestContextPath() + "/login.xhtml");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro no logout", e);
        }
    }

    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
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

    public boolean isAdmin() {
        return currentUser != null &&
               currentUser.getRole() != null &&
               "ADMIN".equals(currentUser.getRole().name());
    }

    public boolean isDoctor() {
        return currentUser != null &&
               currentUser.getRole() != null &&
               "DOCTOR".equals(currentUser.getRole().name());
    }

    public boolean isAttendant() {
        return currentUser != null &&
               currentUser.getRole() != null &&
               "ATTENDANT".equals(currentUser.getRole().name());
    }

    public boolean isManager() {
        return currentUser != null &&
               currentUser.getRole() != null &&
               "MANAGER".equals(currentUser.getRole().name());
    }
    
}
