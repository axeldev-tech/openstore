package com.openstore.waste.domain.exception;

import com.openstore.commons.error.NotFoundException;

public class ProductoNoEncontradoException extends NotFoundException {

    public ProductoNoEncontradoException(String identificador) {
        super("PRODUCTO_NO_ENCONTRADO", "No existe el producto " + identificador);
    }
}
