package com.openstore.commons.error;

/** Recurso inexistente. Se traduce a HTTP 404. */
public class NotFoundException extends BusinessException {

    public NotFoundException(String code, String message) {
        super(code, message);
    }
}
