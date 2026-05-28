package br.ufes.inf.dwws.medhub.patient.controller;

import br.ufes.inf.dwws.medhub.patient.domain.Patient;
import br.ufes.inf.dwws.medhub.patient.service.ManagePatientsService;
import br.ufes.inf.labes.jbutler.ejb.application.CrudService;
import br.ufes.inf.labes.jbutler.ejb.controller.CrudController;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named
@ViewScoped
public class ManagePatientsController extends CrudController<Patient> {

    @EJB
    private ManagePatientsService managePatientsService;

    @Override
    protected CrudService<Patient> getCrudService() {
        return managePatientsService;
    }

    @Override
    public String getBundleName() {
        return "msgs";
    }

    @Override
    public String getBundlePrefix() {
        return "managePatients";
    }
}
