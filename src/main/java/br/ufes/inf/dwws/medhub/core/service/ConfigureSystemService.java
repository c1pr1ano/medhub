package br.ufes.inf.dwws.medhub.core.service;

public interface ConfigureSystemService {
    void installSystem() throws SystemAlreadyInstalledException;
}