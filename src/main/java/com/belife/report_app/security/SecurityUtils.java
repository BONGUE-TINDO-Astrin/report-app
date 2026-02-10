package com.belife.report_app.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    /**
     * Récupère l'utilisateur connecté actuellement.
     * @return UserPrincipal ou null si personne n'est connecté
     */
    public static UserPrincipal getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal) {
            return (UserPrincipal) auth.getPrincipal();
        }
        return null;
    }

    /**
     * Vérifie si l'utilisateur possède un rôle spécifique.
     * @param role Le nom du rôle (ex: "ADMIN"). La méthode ajoute automatiquement "ROLE_" si besoin.
     */
    public static boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        String roleToCheck = role.startsWith("ROLE_") ? role : "ROLE_" + role;

        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (authority.getAuthority().equals(roleToCheck)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Vérifie si l'utilisateur est connecté.
     */
    public static boolean isAuthenticated() {
        return getCurrentUser() != null;
    }
}