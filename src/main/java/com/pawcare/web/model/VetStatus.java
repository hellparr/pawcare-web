package com.pawcare.web.model;

public enum VetStatus {
    PENDIENTE("En revisión"),
    APROBADO("Aprobado"),
    RECHAZADO("Rechazado");

    private final String label;

    VetStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
