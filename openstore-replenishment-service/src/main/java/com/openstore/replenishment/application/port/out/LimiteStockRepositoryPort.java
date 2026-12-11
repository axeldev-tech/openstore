package com.openstore.replenishment.application.port.out;

import java.util.Optional;

import com.openstore.replenishment.domain.model.LimiteStock;

public interface LimiteStockRepositoryPort {

    void upsert(LimiteStock limiteStock);

    Optional<LimiteStock> buscarPorTiendaYProducto(
            Long tiendaId, Long productoId);
}