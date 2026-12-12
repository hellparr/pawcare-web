package com.pawcare.web.model;

import jakarta.persistence.*;

// Tabla aparte para que listar mascotas no cargue los bytes de cada foto.
@Entity
@Table(name = "mascota_fotos")
public class PetPhoto {
    @Id
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mascota_id")
    private Pet pet;

    @Column(nullable = false, length = 30)
    private String contentType;

    @Lob
    @Column(nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] data;

    protected PetPhoto() {}

    public PetPhoto(Pet pet, String contentType, byte[] data) {
        this.pet = pet;
        this.contentType = contentType;
        this.data = data;
    }

    public Long getId() { return id; }
    public Pet getPet() { return pet; }
    public String getContentType() { return contentType; }
    public byte[] getData() { return data; }
}
