package com.openstore.replenishment.infrastructure.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.openstore.replenishment.application.port.out.LimiteStockRepositoryPort;
import com.openstore.replenishment.domain.model.LimiteStock;
import java.util.Optional;

/**
 * Adaptador de persistencia para los límites de stock.
 */
@Component
public class LimiteStockPersistenceAdapter
        implements LimiteStockRepositoryPort {

    private final LimiteStockJpaRepository repository;

    public LimiteStockPersistenceAdapter(
            LimiteStockJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void upsert(LimiteStock limiteStock) {

        repository.upsert(
                limiteStock.tiendaId(),
                limiteStock.productoId(),
                limiteStock.minimo(),
                limiteStock.maximo()
        );
    }

    @Override
    public Optional<LimiteStock> buscarPorTiendaYProducto(
            Long tiendaId, Long productoId) {

        return repository.findByTiendaIdAndProductoId(tiendaId, productoId)
                .map(entity -> new LimiteStock(
                        entity.getTiendaId(),
                        entity.getProductoId(),
                        entity.getStockMinimo(),
                        entity.getStockMaximo()
                ));
    }
}