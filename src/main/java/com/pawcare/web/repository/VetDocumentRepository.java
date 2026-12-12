package com.pawcare.web.repository;

import com.pawcare.web.model.VetDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface VetDocumentRepository extends JpaRepository<VetDocument, Long> {
    @Query("select d.id as id, d.vet.id as vetId, d.fileName as fileName, d.contentType as contentType, d.size as size"
        + " from VetDocument d order by d.id")
    List<VetDocumentInfo> findAllInfo();
}
