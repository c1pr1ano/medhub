package br.ufes.inf.dwws.medhub.core.service;

import br.ufes.inf.dwws.medhub.core.domain.User;
import br.ufes.inf.labes.jbutler.ejb.application.CrudService;
import br.ufes.inf.labes.jbutler.ejb.application.validation.CrudException;
import jakarta.ejb.Local;

@Local
public interface ManageUsersService extends CrudService<User> {
    void saveWithHashedPassword(User user) throws CrudException;
}