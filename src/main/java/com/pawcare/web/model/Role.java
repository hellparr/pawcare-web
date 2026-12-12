package com.pawcare.web.model;

public enum Role {
    USER("Propietario"),
    VET("Veterinario"),
    ADMIN("Administrador");

    private final String label;

    Role(String label) { this.label = label; }

    public String getLabel() { return label; }
}
