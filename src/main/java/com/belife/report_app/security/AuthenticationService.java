package com.belife.report_app.security;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Service central d'authentification
 * Utilisé par JavaFX (pas par le web)
 */
@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;

    public AuthenticationService(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    public UserPrincipal authenticate(String email, String password) {
        try {
            // 1. Tentative d'authentification
            Authentication request = new UsernamePasswordAuthenticationToken(email, password);
            Authentication result = authenticationManager.authenticate(request);

            // 2. CRUCIAL : On sauvegarde le résultat dans le contexte global (La Session)
            SecurityContextHolder.getContext().setAuthentication(result);

            // 3. On retourne le principal pour usage immédiat si besoin
            return (UserPrincipal) result.getPrincipal();

        } catch (AuthenticationException e) {
            // On nettoie le contexte par sécurité en cas d'échec
            SecurityContextHolder.clearContext();
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
    }

    public void logout() {
        SecurityContextHolder.clearContext();
    }
}
