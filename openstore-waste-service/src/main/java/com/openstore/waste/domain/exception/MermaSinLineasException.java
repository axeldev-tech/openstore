package com.openstore.waste.domain.exception;

import com.openstore.commons.error.BusinessRuleException;

public class MermaSinLineasException extends BusinessRuleException {

    public MermaSinLineasException() {
        super("MERMA_SIN_LINEAS", "La merma debe tener al menos un producto");
    }
}
