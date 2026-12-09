package com.openstore.auth.application.port.out;

public interface PasswordHasherPort {

    boolean coincide(String passwordPlano, String passwordHash);
}
