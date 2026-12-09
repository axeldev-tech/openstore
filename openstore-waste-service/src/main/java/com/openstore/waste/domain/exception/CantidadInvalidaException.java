package com.openstore.waste.domain.exception;

import com.openstore.commons.error.BusinessRuleException;

public class CantidadInvalidaException extends BusinessRuleException {

    public CantidadInvalidaException(String sku, String detalle) {
        super("CANTIDAD_INVALIDA", "Cantidad inválida para el producto " + sku + ": " + detalle);
    }
}
