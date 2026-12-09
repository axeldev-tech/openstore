package com.openstore.commons.error;

/** Otro servicio no respondió a tiempo o devolvió error. Se traduce a HTTP 503. */
public class DependencyUnavailableException extends BusinessException {

    public DependencyUnavailableException(String code, String message, Throwable cause) {
        super(code, message);
        initCause(cause);
    }
}
