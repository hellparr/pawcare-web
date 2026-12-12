package com.pawcare.web.model;

import jakarta.persistence.*;

// Documento de soporte (tarjeta profesional, título...) que el admin revisa antes de aprobar al veterinario.
@Entity
@Table(name = "veterinario_documentos")
public class VetDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private User vet;

    @Column(nullable = false, length = 150)
    private String fileName;
    @Column(nullable = false, length = 30)
    private String contentType;
    @Column(nullable = false)
    private long size;

    @Lob
    @Column(nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] data;

    protected VetDocument() {}

    public VetDocument(User vet, String fileName, String contentType, byte[] data) {
        this.vet = vet;
        this.fileName = fileName;
        this.contentType = contentType;
        this.size = data.length;
        this.data = data;
    }

    public Long getId() { return id; }
    public User getVet() { return vet; }
    public String getFileName() { return fileName; }
    public String getContentType() { return contentType; }
    public long getSize() { return size; }
    public byte[] getData() { return data; }
}
