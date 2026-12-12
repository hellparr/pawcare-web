package com.pawcare.web.repository;

import com.pawcare.web.model.Appointment;
import com.pawcare.web.model.AppointmentStatus;
import com.pawcare.web.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @EntityGraph(attributePaths = {"pet", "vet"})
    List<Appointment> findByOwnerOrderByDateTimeAsc(User owner);

    @EntityGraph(attributePaths = {"pet", "owner"})
    List<Appointment> findByVetOrderByDateTimeAsc(User vet);

    Optional<Appointment> findByIdAndOwner(Long id, User owner);
    Optional<Appointment> findByIdAndVet(Long id, User vet);
    List<Appointment> findByVetAndStatusIn(User vet, Collection<AppointmentStatus> statuses);

    boolean existsByVetAndDateTimeAndStatusIn(User vet, LocalDateTime dateTime, Collection<AppointmentStatus> statuses);
    boolean existsByVetAndDateTimeAndStatusAndIdNot(User vet, LocalDateTime dateTime, AppointmentStatus status, Long id);
    boolean existsByPetIdAndVetEmail(Long petId, String vetEmail);
}
