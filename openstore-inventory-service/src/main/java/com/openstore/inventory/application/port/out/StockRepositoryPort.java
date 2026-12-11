package com.openstore.inventory.application.port.out;

import java.util.List;
import java.util.Optional;

import com.openstore.inventory.domain.model.Stock;

public interface StockRepositoryPort {

    /** Lee el stock bloqueando la fila hasta el fin de la transacción, para que dos descuentos no se pisen. */
    Optional<Stock> buscarParaActualizar(Long tiendaId, Long productoId);

    void guardar(Stock stock);

    List<Stock> buscar(Long tiendaId, List<Long> productoIds);
}
