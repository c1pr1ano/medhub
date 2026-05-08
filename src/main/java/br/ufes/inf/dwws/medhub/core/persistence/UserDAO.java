package br.ufes.inf.dwws.medhub.core.persistence;

import br.ufes.inf.dwws.medhub.core.domain.User;
import br.ufes.inf.labes.jbutler.ejb.persistence.BaseDAO;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.MultiplePersistentObjectsFoundException;
import br.ufes.inf.labes.jbutler.ejb.persistence.exceptions.PersistentObjectNotFoundException;
import jakarta.ejb.Local;

@Local
public interface UserDAO extends BaseDAO<User> {
    User retrieveByUsername(String username)
        throws PersistentObjectNotFoundException, MultiplePersistentObjectsFoundException;
}