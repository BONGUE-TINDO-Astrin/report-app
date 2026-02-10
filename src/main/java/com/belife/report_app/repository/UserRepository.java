package com.belife.report_app.repository;

import com.belife.report_app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // On en aura besoin pour le Login
    Optional<User> findByEmail(String email);

    // Pour vérifier si un user existe déjà avant création
    boolean existsByUsername(String username);
}