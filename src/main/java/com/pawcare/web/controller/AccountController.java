package com.pawcare.web.controller;

import com.pawcare.web.service.UserService;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Acciones sobre la propia cuenta, disponibles para cualquier rol.
@Controller
@RequestMapping("/cuenta")
public class AccountController {
    // Páginas desde las que se abre el modal; cualquier otro valor vuelve a /dashboard.
    private static final Set<String> RETURN_PAGES = Set.of("dashboard", "citas", "vet", "admin");

    private final UserService userService;

    public AccountController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/contrasena")
    public String changePassword(Authentication authentication,
                                 @RequestParam(required = false) String currentPassword,
                                 @RequestParam(required = false) String newPassword,
                                 @RequestParam(required = false) String confirmPassword,
                                 @RequestParam(defaultValue = "dashboard") String returnTo,
                                 RedirectAttributes redirect) {
        try {
            userService.changePassword(authentication.getName(), currentPassword, newPassword, confirmPassword);
            redirect.addFlashAttribute("success", "Contraseña actualizada.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            redirect.addFlashAttribute("openModal", "password-modal");
        }
        return "redirect:/" + (RETURN_PAGES.contains(returnTo) ? returnTo : "dashboard");
    }
}
