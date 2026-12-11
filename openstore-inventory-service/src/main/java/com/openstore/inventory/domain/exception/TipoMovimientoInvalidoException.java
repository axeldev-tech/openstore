package com.openstore.inventory.domain.exception;

import com.openstore.commons.error.BusinessRuleException;

public class TipoMovimientoInvalidoException extends BusinessRuleException {

    public TipoMovimientoInvalidoException(String tipo) {
        super("TIPO_MOVIMIENTO_INVALIDO", "Tipo de movimiento desconocido: " + tipo);
    }
}
