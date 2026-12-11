package com.openstore.waste.domain.exception;

import com.openstore.commons.error.BusinessRuleException;

/** HU04 CA3: rechazar exige un motivo. El controlador ya lo valida (400); el dominio lo protege igual. */
public class MotivoRechazoRequeridoException extends BusinessRuleException {

    public MotivoRechazoRequeridoException() {
        super("MOTIVO_RECHAZO_REQUERIDO", "Para rechazar una merma debe indicar el motivo");
    }
}
