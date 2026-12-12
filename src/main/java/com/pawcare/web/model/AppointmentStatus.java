package com.pawcare.web.model;

public enum AppointmentStatus {
    PENDIENTE("Pendiente"),
    CONFIRMADA("Confirmada"),
    RECHAZADA("Rechazada"),
    CANCELADA("Cancelada"),
    ATENDIDA("Atendida");

    private final String label;

    AppointmentStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
