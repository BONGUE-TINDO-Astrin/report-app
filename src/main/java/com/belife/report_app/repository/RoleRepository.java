package com.belife.report_app.repository;

import com.belife.report_app.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    // Trouve un rôle par son type Enum
    Optional<Role> findByName(String name);
}