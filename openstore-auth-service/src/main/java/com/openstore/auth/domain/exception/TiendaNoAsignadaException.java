package com.openstore.auth.domain.exception;

import com.openstore.commons.error.UnauthorizedException;

public class TiendaNoAsignadaException extends UnauthorizedException {

    public TiendaNoAsignadaException() {
        super("TIENDA_NO_ASIGNADA", "El usuario no tiene acceso a la tienda solicitada");
    }
}
