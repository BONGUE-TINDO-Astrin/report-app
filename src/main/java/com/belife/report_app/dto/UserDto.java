package com.belife.report_app.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;
import java.util.stream.Collectors;

@Getter @Setter
public class UserDto {
    private Long id;
    private String username;
    private String password;
    private String email;

    // Pour la vue, on veut juste la liste des types (ADMIN, USER)
    private Set<RoleDto> roles;

    // Helper pour afficher dans le tableau JavaFX
    public String getRolesString() {
        if (roles == null || roles.isEmpty()) return "";
        // On affiche juste les noms séparés par des virgules
        return roles.stream().map(RoleDto::getName).collect(Collectors.joining(", "));
    }
}
