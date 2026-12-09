package com.openstore.inventory.application.port.in;

import java.math.BigDecimal;
import java.util.List;

/**
 * HU06 – Ajuste de inventario por conteo físico. Responsable: Onil Verano.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: OPERADOR o SUPERVISOR registra la cantidad física contada por producto.</li>
 *   <li>CA2: si la diferencia es ≤ 5 % del stock del sistema, se aplica directamente.</li>
 *   <li>CA3: si es &gt; 5 %, la línea queda PENDIENTE de validación del supervisor.</li>
 *   <li>CA4: si el stock resultante queda bajo el mínimo, se avisa a replenishment-service.</li>
 * </ul>
 * Endpoint: POST /api/inventory/ajustes.
 * TODO(HU06): implementar dominio (Ajuste, AjusteDetalle), servicio, adaptadores y tests (borde 5 % y 5,01 %).
 */
public interface AjustarPorConteoUseCase {

    ResultadoAjuste ajustar(AjusteCommand command);

    record AjusteCommand(Long tiendaId, Long divisionId, Long usuarioId, List<Conteo> conteos) {
    }

    record Conteo(Long productoId, BigDecimal cantidadFisica) {
    }

    record ResultadoAjuste(Long ajusteId, int lineasAplicadas, int lineasPendientes) {
    }
}
