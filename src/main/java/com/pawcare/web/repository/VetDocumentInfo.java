package com.pawcare.web.repository;

// Datos de un documento sin sus bytes, para listarlos en el panel de administración.
public interface VetDocumentInfo {
    Long getId();
    Long getVetId();
    String getFileName();
    String getContentType();
    Long getSize();

    default String getSizeLabel() {
        long size = getSize();
        return size < 1024 * 1024 ? Math.max(1, size / 1024) + " KB" : String.format("%.1f MB", size / (1024.0 * 1024));
    }
}
