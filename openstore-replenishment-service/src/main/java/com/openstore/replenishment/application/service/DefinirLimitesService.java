package com.openstore.replenishment.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.replenishment.application.port.in.DefinirLimitesUseCase;
import com.openstore.replenishment.application.port.out.LimiteStockRepositoryPort;
import com.openstore.replenishment.domain.model.LimiteStock;

/**
 * Implementación del caso de uso HU07.
 */
@Service
public class DefinirLimitesService implements DefinirLimitesUseCase {

    private final LimiteStockRepositoryPort repository;

    public DefinirLimitesService(LimiteStockRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void definir(Long tiendaId, Long productoId,
                        java.math.BigDecimal minimo,
                        java.math.BigDecimal maximo) {

        LimiteStock limiteStock = new LimiteStock(
                tiendaId,
                productoId,
                minimo,
                maximo
        );

        repository.upsert(limiteStock);
    }
}