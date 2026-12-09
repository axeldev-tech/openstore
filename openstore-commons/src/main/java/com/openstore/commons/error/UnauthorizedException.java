package com.openstore.commons.error;

/** Credenciales inválidas o usuario sin acceso a la tienda solicitada. Se traduce a HTTP 401. */
public class UnauthorizedException extends BusinessException {

    public UnauthorizedException(String code, String message) {
        super(code, message);
    }
}
