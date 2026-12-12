package com.pawcare.web.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "citas")
public class Appointment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mascota_id")
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "propietario_id")
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veterinario_id")
    private User vet;

    @Column(nullable = false)
    private LocalDateTime dateTime;
    @Column(nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private AppointmentStatus status = AppointmentStatus.PENDIENTE;

    // Respuesta del veterinario: motivo de rechazo o indicaciones.
    @Column(length = 500)
    private String vetNote;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Appointment() {}

    public Appointment(Pet pet, User owner, User vet, LocalDateTime dateTime, String reason) {
        this.pet = pet;
        this.owner = owner;
        this.vet = vet;
        this.dateTime = dateTime;
        this.reason = reason;
    }

    // Pendiente o confirmada y todavía no ha pasado: aparece en "Próximas", el resto va al historial.
    public boolean isUpcoming() {
        return (status == AppointmentStatus.PENDIENTE || status == AppointmentStatus.CONFIRMADA)
            && dateTime.isAfter(LocalDateTime.now());
    }

    public boolean isAttendable() {
        return status == AppointmentStatus.CONFIRMADA && !dateTime.toLocalDate().isAfter(LocalDate.now());
    }

    public Long getId() { return id; }
    public Pet getPet() { return pet; }
    public User getOwner() { return owner; }
    public User getVet() { return vet; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getReason() { return reason; }
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public String getVetNote() { return vetNote; }
    public void setVetNote(String vetNote) { this.vetNote = vetNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
