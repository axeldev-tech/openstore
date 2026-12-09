package com.openstore.commons.error;

/** Transición de estado no permitida (por ejemplo, validar una merma ya validada). HTTP 409. */
public class InvalidStateException extends BusinessException {

    public InvalidStateException(String code, String message) {
        super(code, message);
    }
}
