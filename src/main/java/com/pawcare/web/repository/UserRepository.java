package com.pawcare.web.repository;

import com.pawcare.web.model.Role;
import com.pawcare.web.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByEmailAndBlockedTrue(String email);
    boolean existsByRole(Role role);
    List<User> findAllByOrderByCreatedAtDesc();
}
