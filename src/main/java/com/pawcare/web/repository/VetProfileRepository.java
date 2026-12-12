package com.pawcare.web.repository;

import com.pawcare.web.model.VetProfile;
import com.pawcare.web.model.VetStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VetProfileRepository extends JpaRepository<VetProfile, Long> {
    @EntityGraph(attributePaths = "user")
    List<VetProfile> findByStatusAndUserBlockedFalseOrderByUserFullNameAsc(VetStatus status);

    @EntityGraph(attributePaths = "user")
    List<VetProfile> findByStatusOrderByUserCreatedAtAsc(VetStatus status);

    @EntityGraph(attributePaths = "user")
    Optional<VetProfile> findByIdAndStatusAndUserBlockedFalse(Long id, VetStatus status);
}
