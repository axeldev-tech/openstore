package com.openstore.inventory.application.port.in;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrato de stock que consume waste-service al aprobar una merma (HU05). Responsable: Onil Verano.
 *
 * <p>Endpoint: POST /api/inventory/stock/movimientos
 * <pre>
 * { "tiendaId": 1, "tipo": "MERMA", "referencia": "MER-2026-000001",
 *   "lineas": [ { "productoId": 3, "cantidad": 2.000 } ] }
 * </pre>
 * Reglas:
 * <ul>
 *   <li>Idempotente: si ya existe un movimiento con la misma (referencia, productoId), no vuelve a descontar
 *       y responde 200 (índice único uk_movimiento_referencia).</li>
 *   <li>Cada movimiento guarda el saldo resultante (kardex).</li>
 *   <li>Si el stock resultante queda bajo el mínimo, avisa a replenishment-service (ver ReposicionPort).</li>
 * </ul>
 * TODO: implementar servicio, adaptador JPA (con bloqueo optimista por version) y controlador.
 */
public interface RegistrarMovimientoUseCase {

    void registrar(RegistrarMovimientoCommand command);

    record RegistrarMovimientoCommand(Long tiendaId, String tipo, String referencia, List<Linea> lineas) {
    }

    record Linea(Long productoId, BigDecimal cantidad) {
    }
}
