package com.openstore.commons.security;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración de seguridad común.
 *
 * @param jwtSecret   secreto HMAC compartido (mínimo 32 caracteres). Lo emite auth-service y lo validan todos.
 * @param publicPaths rutas que no exigen token (por ejemplo /api/auth/login).
 */
@ConfigurationProperties(prefix = "openstore.security")
public record OpenStoreSecurityProperties(String jwtSecret, List<String> publicPaths) {

    public OpenStoreSecurityProperties {
        publicPaths = publicPaths == null ? List.of() : List.copyOf(publicPaths);
    }
}
