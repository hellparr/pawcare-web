package com.pawcare.web.config;

import com.pawcare.web.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

// Si un admin bloquea una cuenta con sesión abierta, la saca en su siguiente petición
// en vez de esperar a que la sesión expire. No es @Component para que solo corra dentro de Spring Security.
public class BlockedUserFilter extends OncePerRequestFilter {
    private final UserRepository users;

    public BlockedUserFilter(UserRepository users) {
        this.users = users;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)
                && users.existsByEmailAndBlockedTrue(auth.getName())) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
            response.sendRedirect("/login?bloqueado");
            return;
        }
        chain.doFilter(request, response);
    }
}
