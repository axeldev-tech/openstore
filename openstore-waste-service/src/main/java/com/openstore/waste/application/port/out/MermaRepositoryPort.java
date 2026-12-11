package com.openstore.waste.application.port.out;

import java.util.List;
import java.util.Optional;

import com.openstore.waste.domain.model.EstadoMerma;
import com.openstore.waste.domain.model.Merma;

public interface MermaRepositoryPort {

    /**
     * Guarda la merma (nueva o existente) y los cambios de estado pendientes en el historial.
     * Devuelve la merma con id.
     */
    Merma guardar(Merma merma);

    /** Código legible y único, por ejemplo MER-2026-000123. */
    String siguienteCodigo();

    /** Para HU04, HU05 y HU11. */
    Optional<Merma> buscarPorId(Long id);

    /** Bandeja: mermas de la tienda, las más recientes primero. estado null = todas. */
    List<Merma> buscarPorTienda(Long tiendaId, EstadoMerma estado);
}
