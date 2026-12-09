package com.openstore.auth.domain.exception;

import com.openstore.commons.error.UnauthorizedException;

public class CredencialesInvalidasException extends UnauthorizedException {

    public CredencialesInvalidasException() {
        super("CREDENCIALES_INVALIDAS", "Usuario o contraseña incorrectos");
    }
}
