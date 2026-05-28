package br.ufes.inf.dwws.medhub.core.service;

import br.ufes.inf.dwws.medhub.core.domain.User;
import br.ufes.inf.dwws.medhub.core.persistence.UserDAO;
import br.ufes.inf.labes.jbutler.ejb.application.CrudServiceImpl;
import br.ufes.inf.labes.jbutler.ejb.application.validation.CrudException;
import br.ufes.inf.labes.jbutler.ejb.persistence.BaseDAO;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.MultiplePersistentObjectsFoundException;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.PersistentObjectNotFoundException;
// import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

@Stateless
@RolesAllowed("ADMIN")
public class ManageUsersServiceImpl extends CrudServiceImpl<User>
        implements ManageUsersService {

    // Adicione este método:
    @Override
    public void authorize() { }

    @EJB
    private UserDAO userDAO;

    @Inject
    private Pbkdf2PasswordHash passwordHash;

    @Override
    public BaseDAO<User> getDAO() {
        return userDAO;
    }

    @Override
    public void validateCreate(User entity) throws CrudException {
        try {
            userDAO.retrieveByUsername(entity.getUsername());
        } catch (PersistentObjectNotFoundException e) {
            return; // OK — username disponível.
        } catch (MultiplePersistentObjectsFoundException e) {
            // Não deveria acontecer, cai na validação abaixo.
        }
        CrudException ex = addFieldValidationError(null,
                "Já existe um usuário com o username: " + entity.getUsername(),
                "usernameField", "manageUsers.error.existingUsername");
        throw ex;
    }

    @Override
    public void validateUpdate(User entity) throws CrudException {
        // Regra: não pode atualizar para um username já usado por outro usuário.
        try {
            User found = userDAO.retrieveByUsername(entity.getUsername());
            if (!found.getId().equals(entity.getId())) {
                CrudException ex = addFieldValidationError(null,
                        "Já existe um usuário com o username: " + entity.getUsername(),
                        "usernameField", "manageUsers.error.existingUsername");
                throw ex;
            }
        } catch (PersistentObjectNotFoundException e) {
            // OK — username disponível.
        } catch (MultiplePersistentObjectsFoundException e) {
            CrudException ex = addFieldValidationError(null,
                    "Já existe um usuário com o username: " + entity.getUsername(),
                    "usernameField", "manageUsers.error.existingUsername");
            throw ex;
        }
    }

    @Override
    public void validateDelete(User entity) throws CrudException {
        // Regra: não pode excluir o único administrador do sistema.
        if (entity.getRole() != null && "ADMIN".equals(entity.getRole().name())) {
            long adminCount = userDAO.retrieveAll().stream()
                    .filter(u -> u.getRole() != null && "ADMIN".equals(u.getRole().name()))
                    .count();
            if (adminCount <= 1) {
                // Assinatura real: addGlobalValidationError(CrudException, String, String, Object...)
                CrudException ex = addGlobalValidationError(null,
                        "Não é possível excluir o único administrador do sistema.",
                        "manageUsers.error.cannotDeleteLastAdmin", entity);
                throw ex;
            }
        }
    }

    /**
     * Salva o usuário com a senha já criptografada.
     * Chamado pelo controller na criação, para garantir hash correto.
     */
    public void saveWithHashedPassword(User user) throws CrudException {
        String hashed = passwordHash.generate(user.getPassword().toCharArray());
        user.setPassword(hashed);
        create(user);
    }
}
