package com.openstore.waste.domain.exception;

import com.openstore.commons.error.NotFoundException;

/** También se usa cuando la merma es de otra tienda, para no revelar que existe. */
public class MermaNoEncontradaException extends NotFoundException {

    public MermaNoEncontradaException(Long id) {
        super("MERMA_NO_ENCONTRADA", "No existe la merma " + id);
    }
}
