package com.openstore.waste.domain.exception;

import com.openstore.commons.error.BusinessRuleException;

public class MotivoNoPermitidoException extends BusinessRuleException {

    public MotivoNoPermitidoException(Long motivoId, Long divisionId) {
        super("MOTIVO_NO_PERMITIDO", "El motivo " + motivoId + " no aplica a la división " + divisionId);
    }
}
