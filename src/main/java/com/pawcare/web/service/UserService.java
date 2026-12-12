package com.pawcare.web.service;

import com.pawcare.web.model.Role;
import com.pawcare.web.model.User;
import com.pawcare.web.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppointmentService appointmentService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AppointmentService appointmentService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.appointmentService = appointmentService;
    }

    public User register(String fullName, String email, String rawPassword) {
        return register(fullName, email, rawPassword, Role.USER);
    }

    public User register(String fullName, String email, String rawPassword, Role role) {
        if (userRepository.existsByEmail(email.toLowerCase().trim())) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }
        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword, String confirmPassword) {
        User user = userRepository.findByEmail(email).orElseThrow();
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("La contraseña actual no es correcta.");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("La nueva contraseña debe tener mínimo 8 caracteres.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("La confirmación no coincide con la nueva contraseña.");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("La nueva contraseña debe ser distinta a la actual.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
    }

    @Transactional
    public void setBlocked(Long userId, boolean blocked, User admin) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("La cuenta no existe."));
        if (user.isAdmin()) {
            throw new IllegalArgumentException("No se puede bloquear una cuenta de administrador.");
        }
        user.setBlocked(blocked);
        if (blocked && user.isVet()) {
            appointmentService.cancelOpenForVet(user, "La cuenta del veterinario fue suspendida. Agenda con otro profesional.");
        }
    }

    @Transactional
    public void createAdminIfMissing(String email, String rawPassword) {
        if (userRepository.existsByRole(Role.ADMIN)) return;
        if (userRepository.existsByEmail(email.toLowerCase().trim())) {
            log.warn("No se creó el administrador: el correo {} ya pertenece a otra cuenta.", email);
            return;
        }
        register("Administrador", email, rawPassword, Role.ADMIN);
        log.info("Cuenta de administrador creada: {}", email);
    }
}
