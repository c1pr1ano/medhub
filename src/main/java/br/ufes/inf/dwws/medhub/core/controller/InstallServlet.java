package br.ufes.inf.dwws.medhub.core.controller;

import br.ufes.inf.dwws.medhub.core.service.ConfigureSystemService;
import br.ufes.inf.dwws.medhub.core.service.SystemAlreadyInstalledException;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/install")
public class InstallServlet extends HttpServlet {

    @EJB
    private ConfigureSystemService configureSystemService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            configureSystemService.installSystem();
        } catch (SystemAlreadyInstalledException e) {
            // Sistema já instalado, continua para o login
        }
        response.sendRedirect(request.getContextPath() + "/login.xhtml");
    }
}