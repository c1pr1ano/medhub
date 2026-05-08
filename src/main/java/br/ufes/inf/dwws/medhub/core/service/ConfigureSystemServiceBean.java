package br.ufes.inf.dwws.medhub.core.service;

import br.ufes.inf.dwws.medhub.core.domain.User;
import br.ufes.inf.dwws.medhub.core.domain.UserRole;
import br.ufes.inf.dwws.medhub.core.persistence.UserDAO;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class ConfigureSystemServiceBean implements ConfigureSystemService {

    private static final Logger logger =
        Logger.getLogger(ConfigureSystemServiceBean.class.getCanonicalName());

    @Inject
    private Pbkdf2PasswordHash passwordHash;

    @EJB
    private UserDAO userDAO;

    @Override
    public void installSystem() throws SystemAlreadyInstalledException {
        if (userDAO.retrieveCount() > 0) {
            logger.log(Level.WARNING, "Sistema já instalado. Nova instalação abortada.");
            throw new SystemAlreadyInstalledException();
        }

        logger.log(Level.FINE, "Criando conta administrador com login 'admin' e senha 'admin'.");
        String password = passwordHash.generate("admin".toCharArray());
        User admin = new User("MedHub Admin", "admin", password, UserRole.ADMIN);
        userDAO.save(admin);
    }
}