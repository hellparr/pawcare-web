package com.pawcare.web.controller;

import com.pawcare.web.model.User;
import com.pawcare.web.repository.PetRepository;
import com.pawcare.web.repository.UserRepository;
import com.pawcare.web.service.AppointmentService;
import com.pawcare.web.service.VetService;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Citas desde el lado del propietario de la mascota.
@Controller
@RequestMapping("/citas")
public class AppointmentController {
    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final AppointmentService appointmentService;
    private final VetService vetService;

    public AppointmentController(UserRepository userRepository, PetRepository petRepository,
                                 AppointmentService appointmentService, VetService vetService) {
        this.userRepository = userRepository;
        this.petRepository = petRepository;
        this.appointmentService = appointmentService;
        this.vetService = vetService;
    }

    @GetMapping
    public String list(Authentication authentication, Model model) {
        User user = currentUser(authentication);
        AppointmentService.Agenda agenda = appointmentService.agendaForOwner(user);
        model.addAttribute("user", user);
        model.addAttribute("upcoming", agenda.upcoming());
        model.addAttribute("history", agenda.history());
        model.addAttribute("pets", petRepository.findByOwnerOrderByNameAsc(user));
        model.addAttribute("vets", vetService.availableVets());
        model.addAttribute("slots", AppointmentService.SLOTS);
        return "citas";
    }

    @PostMapping
    public String request(Authentication authentication,
                          @RequestParam(required = false) Long petId,
                          @RequestParam(required = false) Long vetId,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                          @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime time,
                          @RequestParam(required = false) String reason,
                          @RequestParam(defaultValue = "dashboard") String returnTo,
                          RedirectAttributes redirect) {
        try {
            appointmentService.request(currentUser(authentication), petId, vetId, date, time, reason);
            redirect.addFlashAttribute("success", "Solicitud enviada. Te avisaremos aquí cuando el veterinario la confirme.");
            return "redirect:/citas";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            redirect.addFlashAttribute("openModal", "cita-modal");
            return "citas".equals(returnTo) ? "redirect:/citas" : "redirect:/dashboard";
        }
    }

    @PostMapping("/{id}/cancelar")
    public String cancel(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
        try {
            appointmentService.cancel(id, currentUser(authentication));
            redirect.addFlashAttribute("success", "Cita cancelada.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/citas";
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
