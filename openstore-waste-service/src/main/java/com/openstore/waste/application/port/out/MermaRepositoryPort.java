package com.openstore.waste.application.port.out;

import java.util.Optional;

import com.openstore.waste.domain.model.Merma;

public interface MermaRepositoryPort {

    /** Guarda la merma y los cambios de estado pendientes en el historial. Devuelve la merma con id. */
    Merma guardar(Merma merma);

    /** Código legible y único, por ejemplo MER-2026-000123. */
    String siguienteCodigo();

    /** Para HU04, HU05 y HU11. */
    Optional<Merma> buscarPorId(Long id);
}
