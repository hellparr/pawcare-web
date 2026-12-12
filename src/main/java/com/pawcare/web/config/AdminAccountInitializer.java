package com.pawcare.web.config;

import com.pawcare.web.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

// Crea la primera cuenta de administrador al arrancar si todavía no existe ninguna.
@Component
public class AdminAccountInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final UserService userService;
    private final String email;
    private final String password;

    public AdminAccountInitializer(UserService userService,
                                   @Value("${pawcare.admin.email:}") String email,
                                   @Value("${pawcare.admin.password:}") String password) {
        this.userService = userService;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            log.warn("Sin ADMIN_EMAIL/ADMIN_PASSWORD: no se crea cuenta de administrador.");
            return;
        }
        userService.createAdminIfMissing(email, password);
    }
}
