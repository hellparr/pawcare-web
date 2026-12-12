package com.pawcare.web.controller;

import com.pawcare.web.model.Appointment;
import com.pawcare.web.model.AppointmentStatus;
import com.pawcare.web.model.User;
import com.pawcare.web.model.VetProfile;
import com.pawcare.web.repository.UserRepository;
import com.pawcare.web.service.AppointmentService;
import com.pawcare.web.service.VetService;
import java.util.List;
import java.util.function.Consumer;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vet")
public class VetController {
    private final UserRepository userRepository;
    private final VetService vetService;
    private final AppointmentService appointmentService;

    public VetController(UserRepository userRepository, VetService vetService, AppointmentService appointmentService) {
        this.userRepository = userRepository;
        this.vetService = vetService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String panel(Authentication authentication, Model model) {
        User user = currentUser(authentication);
        VetProfile profile = vetService.profileOf(user).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        if (profile.isApproved()) {
            AppointmentService.Agenda agenda = appointmentService.agendaForVet(user);
            List<Appointment> requests = agenda.upcoming().stream()
                .filter(a -> a.getStatus() == AppointmentStatus.PENDIENTE).toList();
            List<Appointment> confirmed = agenda.upcoming().stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMADA).toList();
            // Confirmadas de hoy que ya pasaron siguen pendientes de marcar como atendidas.
            List<Appointment> toClose = agenda.history().stream().filter(Appointment::isAttendable).toList();
            model.addAttribute("requests", requests);
            model.addAttribute("confirmed", confirmed);
            model.addAttribute("toClose", toClose);
            model.addAttribute("history", agenda.history().stream().filter(a -> !a.isAttendable()).toList());
        }
        return "vet";
    }

    @PostMapping("/citas/{id}/confirmar")
    public String confirm(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
        return act(authentication, redirect, "Cita confirmada.", vet -> appointmentService.confirm(id, vet));
    }

    @PostMapping("/citas/{id}/rechazar")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String note,
                         Authentication authentication, RedirectAttributes redirect) {
        return act(authentication, redirect, "Solicitud rechazada.", vet -> appointmentService.reject(id, vet, note));
    }

    @PostMapping("/citas/{id}/atendida")
    public String attended(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
        return act(authentication, redirect, "Cita marcada como atendida.", vet -> appointmentService.markAttended(id, vet));
    }

    private String act(Authentication authentication, RedirectAttributes redirect, String success,
                       Consumer<User> action) {
        User vet = currentUser(authentication);
        try {
            if (!vetService.profileOf(vet).map(VetProfile::isApproved).orElse(false)) {
                throw new IllegalArgumentException("Tu cuenta aún no está aprobada para gestionar citas.");
            }
            action.accept(vet);
            redirect.addFlashAttribute("success", success);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/vet";
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
