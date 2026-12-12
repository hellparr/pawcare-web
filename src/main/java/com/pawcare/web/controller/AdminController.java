package com.pawcare.web.controller;

import com.pawcare.web.model.Role;
import com.pawcare.web.model.User;
import com.pawcare.web.model.VetDocument;
import com.pawcare.web.repository.UserRepository;
import com.pawcare.web.service.UserService;
import com.pawcare.web.service.VetService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserRepository userRepository;
    private final UserService userService;
    private final VetService vetService;

    public AdminController(UserRepository userRepository, UserService userService, VetService vetService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.vetService = vetService;
    }

    @GetMapping
    public String panel(Authentication authentication, Model model) {
        List<User> users = userRepository.findAllByOrderByCreatedAtDesc();
        model.addAttribute("user", currentUser(authentication));
        model.addAttribute("users", users);
        model.addAttribute("pendingVets", vetService.pendingVets());
        model.addAttribute("profiles", vetService.profilesByUserId());
        model.addAttribute("documents", vetService.documentsByVet());
        model.addAttribute("ownerCount", users.stream().filter(u -> u.getRole() == Role.USER).count());
        model.addAttribute("vetCount", vetService.availableVets().size());
        model.addAttribute("blockedCount", users.stream().filter(User::isBlocked).count());
        return "admin";
    }

    @PostMapping("/veterinarios/{id}/aprobar")
    public String approve(@PathVariable Long id, RedirectAttributes redirect) {
        return act(redirect, "Veterinario aprobado. Ya puede recibir citas.", () -> vetService.approve(id));
    }

    @PostMapping("/veterinarios/{id}/rechazar")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String note, RedirectAttributes redirect) {
        return act(redirect, "Solicitud del veterinario rechazada.", () -> vetService.reject(id, note));
    }

    @PostMapping("/usuarios/{id}/bloquear")
    public String block(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
        User admin = currentUser(authentication);
        return act(redirect, "Cuenta bloqueada.", () -> userService.setBlocked(id, true, admin));
    }

    @PostMapping("/usuarios/{id}/desbloquear")
    public String unblock(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
        User admin = currentUser(authentication);
        return act(redirect, "Cuenta desbloqueada.", () -> userService.setBlocked(id, false, admin));
    }

    @GetMapping("/documentos/{id}")
    public ResponseEntity<byte[]> document(@PathVariable Long id) {
        return vetService.document(id)
            .map(this::documentResponse)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private ResponseEntity<byte[]> documentResponse(VetDocument doc) {
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(doc.getContentType()))
            .header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.inline().filename(doc.getFileName(), StandardCharsets.UTF_8).build().toString())
            .body(doc.getData());
    }

    private String act(RedirectAttributes redirect, String success, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("success", success);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
