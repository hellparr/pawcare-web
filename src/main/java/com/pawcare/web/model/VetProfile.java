package com.pawcare.web.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// Datos profesionales de un usuario con rol VET. Solo recibe citas cuando un admin lo aprueba.
@Entity
@Table(name = "veterinarios")
public class VetProfile {
    @Id
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private User user;

    @Column(nullable = false, length = 40)
    private String licenseNumber;
    @Column(length = 80)
    private String specialty;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private VetStatus status = VetStatus.PENDIENTE;

    @Column(length = 500)
    private String reviewNote;
    private LocalDateTime reviewedAt;

    protected VetProfile() {}

    public VetProfile(User user, String licenseNumber, String specialty) {
        this.user = user;
        this.licenseNumber = licenseNumber;
        this.specialty = specialty;
    }

    public void approve() {
        status = VetStatus.APROBADO;
        reviewNote = null;
        reviewedAt = LocalDateTime.now();
    }

    public void reject(String note) {
        status = VetStatus.RECHAZADO;
        reviewNote = note;
        reviewedAt = LocalDateTime.now();
    }

    public boolean isApproved() { return status == VetStatus.APROBADO; }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getLicenseNumber() { return licenseNumber; }
    public String getSpecialty() { return specialty; }
    public VetStatus getStatus() { return status; }
    public String getReviewNote() { return reviewNote; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
}
