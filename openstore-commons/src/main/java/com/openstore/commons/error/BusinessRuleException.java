package com.openstore.commons.error;

/** Regla de negocio incumplida con datos válidos en forma. Se traduce a HTTP 422. */
public class BusinessRuleException extends BusinessException {

    public BusinessRuleException(String code, String message) {
        super(code, message);
    }
}
