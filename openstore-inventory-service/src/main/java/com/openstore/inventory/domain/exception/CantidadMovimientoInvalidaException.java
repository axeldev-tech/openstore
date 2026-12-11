package com.openstore.inventory.domain.exception;

import com.openstore.commons.error.BusinessRuleException;

public class CantidadMovimientoInvalidaException extends BusinessRuleException {

    public CantidadMovimientoInvalidaException(Long productoId) {
        super("CANTIDAD_INVALIDA", "La cantidad del movimiento del producto " + productoId + " debe ser mayor que cero");
    }
}
