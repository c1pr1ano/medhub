package br.ufes.inf.labes.mysystem.subsystem.persistence;

import br.ufes.inf.labes.jbutler.ejb.persistence.BaseDAO;
import br.ufes.inf.labes.mysystem.subsystem.domain.MyObject;
import jakarta.ejb.Local;

@Local
public interface MyObjectDAO extends BaseDAO<MyObject> {

}
