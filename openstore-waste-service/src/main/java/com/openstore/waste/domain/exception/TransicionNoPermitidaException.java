package com.openstore.waste.domain.exception;

import com.openstore.commons.error.InvalidStateException;
import com.openstore.waste.domain.model.EstadoMerma;

/** HU04/HU05 CA2: la merma no está en el estado que exige la operación. HTTP 409. */
public class TransicionNoPermitidaException extends InvalidStateException {

    public TransicionNoPermitidaException(String codigo, EstadoMerma actual, EstadoMerma solicitado) {
        super("TRANSICION_NO_PERMITIDA",
                "La merma %s está %s y no puede pasar a %s".formatted(codigo, actual, solicitado));
    }
}
