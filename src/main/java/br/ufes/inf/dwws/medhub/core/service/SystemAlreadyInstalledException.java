package br.ufes.inf.dwws.medhub.core.service;

public class SystemAlreadyInstalledException extends Exception {
    public SystemAlreadyInstalledException() {
        super("System has already been installed.");
    }
}