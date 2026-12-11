package com.openstore.inventory.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase;
import com.openstore.inventory.application.port.out.MovimientoRepositoryPort;
import com.openstore.inventory.application.port.out.StockRepositoryPort;
import com.openstore.inventory.domain.exception.TipoMovimientoInvalidoException;
import com.openstore.inventory.domain.model.MovimientoInventario;
import com.openstore.inventory.domain.model.Stock;
import com.openstore.inventory.domain.model.TipoMovimiento;

/**
 * Registra los movimientos de una referencia en una sola transacción: o se aplican todos los productos o ninguno.
 * Idempotencia: un producto que ya tiene movimiento con esa referencia se omite.
 */
@Service
public class RegistrarMovimientoService implements RegistrarMovimientoUseCase {

    private final StockRepositoryPort stocks;
    private final MovimientoRepositoryPort movimientos;
    private final Clock clock;

    public RegistrarMovimientoService(StockRepositoryPort stocks, MovimientoRepositoryPort movimientos, Clock clock) {
        this.stocks = stocks;
        this.movimientos = movimientos;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ResultadoMovimiento registrar(RegistrarMovimientoCommand command) {
        TipoMovimiento tipo = aTipo(command.tipo());
        LocalDateTime ahora = LocalDateTime.now(clock);
        int aplicados = 0;
        int omitidos = 0;
        for (Map.Entry<Long, BigDecimal> linea : agruparPorProducto(command).entrySet()) {
            Long productoId = linea.getKey();
            if (movimientos.existe(command.referencia(), productoId)) {
                omitidos++;
                continue;
            }
            Stock stock = stocks.buscarParaActualizar(command.tiendaId(), productoId)
                    .orElseGet(() -> Stock.nuevo(command.tiendaId(), productoId));
            stock.aplicar(tipo, linea.getValue());
            stocks.guardar(stock);
            movimientos.guardar(MovimientoInventario.de(stock, tipo, command.referencia(), linea.getValue(), ahora));
            aplicados++;
        }
        return new ResultadoMovimiento(aplicados, omitidos);
    }

    private static Map<Long, BigDecimal> agruparPorProducto(RegistrarMovimientoCommand command) {
        Map<Long, BigDecimal> totales = new LinkedHashMap<>();
        command.lineas().forEach(l -> totales.merge(l.productoId(), l.cantidad(), BigDecimal::add));
        return totales;
    }

    private static TipoMovimiento aTipo(String tipo) {
        try {
            return TipoMovimiento.valueOf(tipo.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new TipoMovimientoInvalidoException(tipo);
        }
    }
}
