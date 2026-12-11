package com.openstore.inventory.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.inventory.application.port.in.ConsultarStockUseCase;
import com.openstore.inventory.application.port.out.StockRepositoryPort;

@Service
public class ConsultarStockService implements ConsultarStockUseCase {

    private final StockRepositoryPort stocks;

    public ConsultarStockService(StockRepositoryPort stocks) {
        this.stocks = stocks;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockActual> consultar(Long tiendaId, List<Long> productoIds) {
        return stocks.buscar(tiendaId, productoIds == null ? List.of() : productoIds).stream()
                .map(s -> new StockActual(s.getProductoId(), s.getCantidad()))
                .toList();
    }
}
