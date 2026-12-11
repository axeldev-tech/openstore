package com.openstore.inventory.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.openstore.inventory.application.port.out.MovimientoRepositoryPort;
import com.openstore.inventory.application.port.out.StockRepositoryPort;
import com.openstore.inventory.domain.model.MovimientoInventario;
import com.openstore.inventory.domain.model.Stock;

/** Adaptador de salida: traduce entre el dominio (Stock, MovimientoInventario) y las entidades JPA. */
@Component
public class StockPersistenceAdapter implements StockRepositoryPort, MovimientoRepositoryPort {

    private final StockJpaRepository stocks;
    private final MovimientoInventarioJpaRepository movimientos;

    public StockPersistenceAdapter(StockJpaRepository stocks, MovimientoInventarioJpaRepository movimientos) {
        this.stocks = stocks;
        this.movimientos = movimientos;
    }

    @Override
    public Optional<Stock> buscarParaActualizar(Long tiendaId, Long productoId) {
        return stocks.findByTiendaIdAndProductoId(tiendaId, productoId).map(StockPersistenceAdapter::aDominio);
    }

    @Override
    public void guardar(Stock stock) {
        StockEntity entity = stock.getId() == null
                ? new StockEntity(stock.getTiendaId(), stock.getProductoId(), stock.getCantidad())
                : stocks.findById(stock.getId()).orElseThrow();
        entity.actualizarCantidad(stock.getCantidad());
        stocks.save(entity);
    }

    @Override
    public List<Stock> buscar(Long tiendaId, List<Long> productoIds) {
        List<StockEntity> encontrados = productoIds.isEmpty()
                ? stocks.findByTiendaIdOrderByProductoId(tiendaId)
                : stocks.findByTiendaIdAndProductoIdInOrderByProductoId(tiendaId, productoIds);
        return encontrados.stream().map(StockPersistenceAdapter::aDominio).toList();
    }

    @Override
    public boolean existe(String referencia, Long productoId) {
        return movimientos.existsByReferenciaAndProductoId(referencia, productoId);
    }

    @Override
    public void guardar(MovimientoInventario m) {
        movimientos.save(new MovimientoInventarioEntity(m.tiendaId(), m.productoId(), m.tipo().name(), m.referencia(),
                m.cantidad(), m.saldoResultante(), m.fecha()));
    }

    private static Stock aDominio(StockEntity e) {
        return Stock.reconstituir(e.getId(), e.getTiendaId(), e.getProductoId(), e.getCantidad(), e.getVersion());
    }
}
