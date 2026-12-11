package com.openstore.inventory.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Línea del kardex. cantidad lleva signo (negativa en salidas) y saldoResultante es el stock después del movimiento.
 * La referencia (por ejemplo, el código de la merma) hace que el movimiento sea idempotente por producto.
 */
public record MovimientoInventario(Long tiendaId, Long productoId, TipoMovimiento tipo, String referencia,
                                   BigDecimal cantidad, BigDecimal saldoResultante, LocalDateTime fecha) {

    public static MovimientoInventario de(Stock stock, TipoMovimiento tipo, String referencia, BigDecimal cantidad,
                                          LocalDateTime fecha) {
        BigDecimal conSigno = tipo.signo() > 0 ? cantidad : cantidad.negate();
        return new MovimientoInventario(stock.getTiendaId(), stock.getProductoId(), tipo, referencia, conSigno,
                stock.getCantidad(), fecha);
    }
}
