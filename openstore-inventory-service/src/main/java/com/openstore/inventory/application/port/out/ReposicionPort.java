package com.openstore.inventory.application.port.out;

import java.math.BigDecimal;

/**
 * Puerto hacia replenishment-service: aviso de stock bajo el mínimo.
 * Contrato: POST /api/replenishment/alertas-stock { tiendaId, productoId, stockActual }.
 * TODO: implementar el adaptador REST con RestClientFactory.
 */
public interface ReposicionPort {

    void avisarStockBajoMinimo(Long tiendaId, Long productoId, BigDecimal stockActual);
}
