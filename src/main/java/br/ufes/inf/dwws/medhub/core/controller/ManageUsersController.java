package br.ufes.inf.dwws.medhub.core.controller;

import br.ufes.inf.dwws.medhub.core.domain.User;
import br.ufes.inf.dwws.medhub.core.domain.UserRole;
import br.ufes.inf.dwws.medhub.core.service.ManageUsersService;
import br.ufes.inf.dwws.medhub.core.service.ManageUsersServiceImpl;
import br.ufes.inf.labes.jbutler.ejb.application.CrudService;
import br.ufes.inf.labes.jbutler.ejb.application.validation.CrudException;
import br.ufes.inf.labes.jbutler.ejb.controller.CrudController;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import org.primefaces.PrimeFaces;
import org.primefaces.context.PrimeRequestContext;

import java.util.List;

@Named
@ViewScoped
public class ManageUsersController extends CrudController<User> {

    @EJB
    private ManageUsersService manageUsersService;

    private final List<UserRole> roles = List.of(UserRole.values());

    @Override
    protected CrudService<User> getCrudService() {
        return manageUsersService;
    }
    @Override
    public String getBundleName() {
        return "msgsManageUsers";
    }

    @Override
    public String getBundlePrefix() {
        return "manageUsers";
    }

    @Override
    public void save() {
        if (selectedEntity != null && selectedEntity.getId() == null) {
            // Criação: criptografa a senha antes de salvar.
            try {
                manageUsersService.authorize();
                prepEntity();
                manageUsersService.validateCreate(selectedEntity);
                ((ManageUsersServiceImpl) manageUsersService)
                        .saveWithHashedPassword(selectedEntity);
                addGlobalI18nMessage(getBundleName(), FacesMessage.SEVERITY_INFO,
                        getBundlePrefix() + ".text.createSucceeded",
                        new Object[]{summarizeSelectedEntity()});
                if (entities != null)
                    entities.add(selectedEntity);
                else
                    reloadLazyCount();
            } catch (CrudException crudException) {
                PrimeRequestContext.getCurrentInstance()
                        .getCallbackParams().put("validationError", true);
                for (var error : crudException) {
                    if (error.getFieldName() != null)
                        addFieldI18nMessage(getFieldName(error.getFieldName()), getBundleName(),
                                FacesMessage.SEVERITY_ERROR,
                                error.getMessageKey(), error.getMessageParams(),
                                error.getMessageKey(), error.getMessageParams());
                    else
                        addGlobalI18nMessage(getBundleName(), FacesMessage.SEVERITY_ERROR,
                                error.getMessageKey(), error.getMessageParams(),
                                error.getMessageKey(), error.getMessageParams());
                }
            }
            PrimeFaces.current().ajax().update("form:dt-entities");
        } else {
            // Edição: comportamento padrão (não altera senha).
            super.save();
        }
    }

    public List<UserRole> getRoles() {
        return roles;
    }
}
