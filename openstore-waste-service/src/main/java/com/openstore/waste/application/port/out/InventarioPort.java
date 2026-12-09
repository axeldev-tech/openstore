package com.openstore.waste.application.port.out;

import java.math.BigDecimal;
import java.util.List;

/**
 * Puerto hacia inventory-service (usado por HU05).
 * Contrato: POST /api/inventory/stock/movimientos, idempotente por (referencia, productoId).
 * TODO(HU05): implementar el adaptador en infrastructure/adapter/out/rest con RestClientFactory.
 */
public interface InventarioPort {

    void descontarStock(Long tiendaId, String referencia, List<LineaDescuento> lineas);

    record LineaDescuento(Long productoId, BigDecimal cantidad) {
    }
}
