package br.ufes.inf.labes.mysystem.subsystem.service;

import br.ufes.inf.labes.jbutler.ejb.application.CrudServiceImpl;
import br.ufes.inf.labes.jbutler.ejb.persistence.BaseDAO;
import br.ufes.inf.labes.mysystem.subsystem.domain.MyObject;
import br.ufes.inf.labes.mysystem.subsystem.persistence.MyObjectDAO;
import jakarta.annotation.security.PermitAll;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

@Stateless
@PermitAll
public class ManageMyObjectsServiceImpl extends CrudServiceImpl<MyObject>
        implements ManageMyObjectsService {
    @EJB
    private MyObjectDAO myObjectDAO;

    @Override
    public BaseDAO<MyObject> getDAO() {
        return myObjectDAO;
    }
}
