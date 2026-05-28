package br.ufes.inf.dwws.medhub.core.domain;

public enum UserRole {
    ADMIN("admin"),
    DOCTOR("doctor"),
    ATTENDANT("attendant"),
    MANAGER("manager");

    private final String key;

    UserRole(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
