package com.openstore.inventory.application.port.in;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrato de stock que consume waste-service al aprobar una merma (HU05).
 *
 * <p>Endpoint: POST /api/inventory/stock/movimientos
 * <pre>
 * { "tiendaId": 1, "tipo": "MERMA", "referencia": "MER-2026-000001",
 *   "lineas": [ { "productoId": 3, "cantidad": 2.000 } ] }
 * </pre>
 * Reglas:
 * <ul>
 *   <li>Idempotente: si ya existe un movimiento con la misma (referencia, productoId), no vuelve a descontar
 *       (índice único uk_movimiento_referencia).</li>
 *   <li>Cada movimiento guarda el saldo resultante (kardex).</li>
 * </ul>
 * TODO(HU08, Mario): si el stock resultante queda bajo el mínimo, avisar a replenishment-service (ReposicionPort).
 */
public interface RegistrarMovimientoUseCase {

    ResultadoMovimiento registrar(RegistrarMovimientoCommand command);

    record RegistrarMovimientoCommand(Long tiendaId, String tipo, String referencia, List<Linea> lineas) {
    }

    record Linea(Long productoId, BigDecimal cantidad) {
    }

    /** aplicados: productos descontados ahora; omitidos: ya estaban aplicados con esa referencia. */
    record ResultadoMovimiento(int aplicados, int omitidos) {
    }
}
