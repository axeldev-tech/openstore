package com.openstore.commons.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Usuario autenticado de la petición actual, leído del JWT.
 * Los controladores toman tiendaId y usuarioId de aquí, nunca del cuerpo de la petición.
 */
public record CurrentUser(Long usuarioId, String username, Long tiendaId, String rol, String token) {

    public static CurrentUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken jwtAuth)) {
            throw new IllegalStateException("No hay un usuario autenticado con JWT en el contexto");
        }
        Jwt jwt = jwtAuth.getToken();
        return new CurrentUser(
                Long.valueOf(jwt.getSubject()),
                jwt.getClaimAsString(JwtClaims.USERNAME),
                toLong(jwt.getClaim(JwtClaims.TIENDA_ID)),
                jwt.getClaimAsString(JwtClaims.ROL),
                jwt.getTokenValue());
    }

    private static Long toLong(Object value) {
        if (value instanceof Number n) {
            return n.longValue();
        }
        return value == null ? null : Long.valueOf(value.toString());
    }
}
