package com.pawcare.web.controller;

import com.pawcare.web.model.Pet;
import com.pawcare.web.model.User;
import com.pawcare.web.repository.PetRepository;
import com.pawcare.web.repository.UserRepository;
import com.pawcare.web.service.UserService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Validated
public class HomeController {
    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final UserService userService;

    public HomeController(UserRepository userRepository, PetRepository petRepository, UserService userService) {
        this.userRepository = userRepository;
        this.petRepository = petRepository;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() { return "index"; }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        return isLoggedIn(authentication) ? "redirect:/dashboard" : "login";
    }

    @GetMapping("/registro")
    public String registerForm(Authentication authentication) {
        return isLoggedIn(authentication) ? "redirect:/dashboard" : "registro";
    }

    private boolean isLoggedIn(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
            && !(authentication instanceof AnonymousAuthenticationToken);
    }

    @PostMapping("/registro")
    public String register(@RequestParam @NotBlank String fullName,
                           @RequestParam @Email String email,
                           @RequestParam @Size(min = 8) String password,
                           RedirectAttributes redirect) {
        try {
            userService.register(fullName, email, password);
            redirect.addFlashAttribute("success", "Cuenta creada. Ahora puedes iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/registro";
        }
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public String invalidRegistration(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Revisa los datos: nombre obligatorio, correo válido y contraseña de mínimo 8 caracteres.");
        return "redirect:/registro";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("pets", petRepository.findByOwnerOrderByNameAsc(user));
        model.addAttribute("pet", new Pet());
        return "dashboard";
    }

    @PostMapping("/mascotas")
    public String addPet(Authentication authentication,
                          @RequestParam String name,
                          @RequestParam String species,
                          @RequestParam(required = false) String breed,
                          @RequestParam(required = false) String sex,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthDate,
                          @RequestParam(required = false) Double weight,
                          @RequestParam(required = false) String notes,
                          RedirectAttributes redirect) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        Pet pet = new Pet();
        pet.setName(name.trim());
        pet.setSpecies(species);
        pet.setBreed(breed);
        pet.setSex(sex == null || sex.isBlank() ? null : sex);
        pet.setBirthDate(birthDate != null && birthDate.isAfter(LocalDate.now()) ? null : birthDate);
        pet.setWeight(weight);
        pet.setNotes(notes);
        pet.setOwner(user);
        petRepository.save(pet);
        redirect.addFlashAttribute("success", "Mascota guardada correctamente.");
        return "redirect:/dashboard";
    }
}
