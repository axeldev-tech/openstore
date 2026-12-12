package com.openstore.waste.application.port.out;

import java.util.List;

import com.openstore.waste.domain.model.CambioEstado;

/** Lectura del historial de estados de una merma (HU11). */
public interface MermaHistorialPort {

    /** Cambios de estado de la merma en orden cronológico (el más antiguo primero). */
    List<CambioEstado> consultar(Long mermaId);
}
