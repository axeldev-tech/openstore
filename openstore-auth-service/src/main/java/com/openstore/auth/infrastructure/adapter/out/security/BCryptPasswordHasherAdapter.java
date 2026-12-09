package com.openstore.auth.infrastructure.adapter.out.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.openstore.auth.application.port.out.PasswordHasherPort;

@Component
public class BCryptPasswordHasherAdapter implements PasswordHasherPort {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public boolean coincide(String passwordPlano, String passwordHash) {
        return passwordPlano != null && encoder.matches(passwordPlano, passwordHash);
    }
}
