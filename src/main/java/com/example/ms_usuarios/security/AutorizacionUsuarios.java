package com.example.ms_usuarios.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Reglas de autorizacion reutilizables desde @PreAuthorize, por ejemplo:
 *   @PreAuthorize("@autorizacion.esAdminOPropietario(#id, authentication)")
 * Asi los controladores y servicios no tienen "ifs" de seguridad.
 */
@Component("autorizacion")
public class AutorizacionUsuarios {

    public boolean esAdminOPropietario(Long id, Authentication authentication) {
        return tieneRol(authentication, "ROLE_ADMIN")
                || tieneRol(authentication, "ROLE_SERVICE")
                || (id != null && id.equals(uid(authentication)));
    }

    public static Long uid(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwt
                && jwt.getToken().getClaims().get("uid") instanceof Number n) {
            return n.longValue();
        }
        return null;
    }

    private static boolean tieneRol(Authentication authentication, String rol) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(rol));
    }
}
