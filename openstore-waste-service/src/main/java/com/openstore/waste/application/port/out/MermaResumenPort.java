package com.openstore.waste.application.port.out;

import java.time.LocalDateTime;
import java.util.List;

import com.openstore.waste.domain.model.Merma;

/** Lectura de mermas de un periodo para el resumen del dashboard (HU10). */
public interface MermaResumenPort {

    /**
     * Mermas registradas en [desde, hastaExclusivo), con sus líneas.
     *
     * @param tiendaId tienda a consultar; null = todas las tiendas
     */
    List<Merma> buscarEnPeriodo(Long tiendaId, LocalDateTime desde, LocalDateTime hastaExclusivo);
}
