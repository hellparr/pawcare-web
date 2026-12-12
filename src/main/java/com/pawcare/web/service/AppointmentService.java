package com.pawcare.web.service;

import com.pawcare.web.model.Appointment;
import com.pawcare.web.model.AppointmentStatus;
import com.pawcare.web.model.Pet;
import com.pawcare.web.model.User;
import com.pawcare.web.model.VetProfile;
import com.pawcare.web.model.VetStatus;
import com.pawcare.web.repository.AppointmentRepository;
import com.pawcare.web.repository.PetRepository;
import com.pawcare.web.repository.VetProfileRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
    // Horarios de atención: cada 30 minutos de 8:00 a 17:30.
    public static final List<LocalTime> SLOTS = Stream.iterate(LocalTime.of(8, 0), t -> t.plusMinutes(30))
        .limit(20).toList();
    private static final Set<AppointmentStatus> OPEN = EnumSet.of(AppointmentStatus.PENDIENTE, AppointmentStatus.CONFIRMADA);

    private final AppointmentRepository appointmentRepository;
    private final PetRepository petRepository;
    private final VetProfileRepository vetProfileRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, PetRepository petRepository,
                              VetProfileRepository vetProfileRepository) {
        this.appointmentRepository = appointmentRepository;
        this.petRepository = petRepository;
        this.vetProfileRepository = vetProfileRepository;
    }

    /** Citas separadas en próximas (de la más cercana a la más lejana) e historial (de la más reciente a la más antigua). */
    public record Agenda(List<Appointment> upcoming, List<Appointment> history) {
        static Agenda of(List<Appointment> sortedAsc) {
            List<Appointment> upcoming = new ArrayList<>();
            List<Appointment> history = new ArrayList<>();
            sortedAsc.forEach(a -> (a.isUpcoming() ? upcoming : history).add(a));
            Collections.reverse(history);
            return new Agenda(upcoming, history);
        }
    }

    @Transactional(readOnly = true)
    public Agenda agendaForOwner(User owner) {
        return Agenda.of(appointmentRepository.findByOwnerOrderByDateTimeAsc(owner));
    }

    @Transactional(readOnly = true)
    public Agenda agendaForVet(User vet) {
        return Agenda.of(appointmentRepository.findByVetOrderByDateTimeAsc(vet));
    }

    @Transactional
    public Appointment request(User owner, Long petId, Long vetId, LocalDate date, LocalTime time, String reason) {
        Pet pet = petRepository.findByIdAndOwner(petId, owner)
            .orElseThrow(() -> new IllegalArgumentException("Selecciona una de tus mascotas."));
        VetProfile vet = vetProfileRepository.findByIdAndStatusAndUserBlockedFalse(vetId, VetStatus.APROBADO)
            .orElseThrow(() -> new IllegalArgumentException("El veterinario elegido no está disponible."));
        if (date == null || time == null || !SLOTS.contains(time)) {
            throw new IllegalArgumentException("Elige una fecha y un horario de atención válidos.");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Cuéntale al veterinario el motivo de la cita.");
        }
        LocalDateTime dateTime = date.atTime(time);
        if (!dateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La cita debe ser en una fecha y hora futuras.");
        }
        if (dateTime.isAfter(LocalDateTime.now().plusYears(1))) {
            throw new IllegalArgumentException("Solo puedes agendar con hasta un año de anticipación.");
        }
        if (appointmentRepository.existsByVetAndDateTimeAndStatusIn(vet.getUser(), dateTime, OPEN)) {
            throw new IllegalArgumentException("El veterinario ya tiene una cita en ese horario. Elige otra hora.");
        }
        return appointmentRepository.save(new Appointment(pet, owner, vet.getUser(), dateTime, reason.trim()));
    }

    @Transactional
    public void cancel(Long id, User owner) {
        Appointment appointment = appointmentRepository.findByIdAndOwner(id, owner).orElseThrow(this::notFound);
        if (!appointment.isUpcoming()) {
            throw new IllegalArgumentException("Esta cita ya no se puede cancelar.");
        }
        appointment.setStatus(AppointmentStatus.CANCELADA);
    }

    @Transactional
    public void confirm(Long id, User vet) {
        Appointment appointment = appointmentRepository.findByIdAndVet(id, vet).orElseThrow(this::notFound);
        if (appointment.getStatus() != AppointmentStatus.PENDIENTE || !appointment.isUpcoming()) {
            throw new IllegalArgumentException("Solo se pueden confirmar solicitudes pendientes y futuras.");
        }
        if (appointmentRepository.existsByVetAndDateTimeAndStatusAndIdNot(
                vet, appointment.getDateTime(), AppointmentStatus.CONFIRMADA, id)) {
            throw new IllegalArgumentException("Ya confirmaste otra cita en ese horario.");
        }
        appointment.setStatus(AppointmentStatus.CONFIRMADA);
    }

    @Transactional
    public void reject(Long id, User vet, String note) {
        Appointment appointment = appointmentRepository.findByIdAndVet(id, vet).orElseThrow(this::notFound);
        if (appointment.getStatus() != AppointmentStatus.PENDIENTE) {
            throw new IllegalArgumentException("Solo se pueden rechazar solicitudes pendientes.");
        }
        appointment.setStatus(AppointmentStatus.RECHAZADA);
        appointment.setVetNote(note == null || note.isBlank() ? null : note.trim());
    }

    @Transactional
    public void markAttended(Long id, User vet) {
        Appointment appointment = appointmentRepository.findByIdAndVet(id, vet).orElseThrow(this::notFound);
        if (!appointment.isAttendable()) {
            throw new IllegalArgumentException("Solo se pueden marcar como atendidas las citas confirmadas de hoy o anteriores.");
        }
        appointment.setStatus(AppointmentStatus.ATENDIDA);
    }

    /** Cancela las citas abiertas de un veterinario que deja de estar disponible, para que los dueños puedan reagendar. */
    @Transactional
    public void cancelOpenForVet(User vet, String note) {
        appointmentRepository.findByVetAndStatusIn(vet, OPEN).forEach(a -> {
            a.setStatus(AppointmentStatus.CANCELADA);
            a.setVetNote(note);
        });
    }

    private IllegalArgumentException notFound() {
        return new IllegalArgumentException("La cita no existe.");
    }
}
