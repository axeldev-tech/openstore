package com.openstore.waste.domain.exception;

import com.openstore.commons.error.BusinessRuleException;

public class LoteRequeridoException extends BusinessRuleException {

    public LoteRequeridoException(String sku) {
        super("LOTE_REQUERIDO", "El motivo seleccionado exige indicar el lote del producto " + sku);
    }
}
