package com.openstore.waste.application.port.in;

import java.math.BigDecimal;
import java.util.List;

/**
 * HU03 – Registrar merma (IMPLEMENTACIÓN DE REFERENCIA). Responsable: Alex Tasilla.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: OPERADOR, SUPERVISOR o JEFE registra una merma de su tienda activa eligiendo división y,
 *       por cada producto, motivo y cantidad. El producto se identifica por EAN (lector USB) o SKU.</li>
 *   <li>CA2: las líneas se arman en memoria en el frontend y se registran en una sola operación
 *       (1 cabecera + N detalles) en estado REGISTRADA.</li>
 *   <li>CA3: productos con unidad UND no aceptan cantidades decimales; el motivo debe aplicar a la división;
 *       si el motivo exige lote, el lote es obligatorio.</li>
 *   <li>CA4: se guarda el costo de cada línea con el costo unitario vigente y se anota el historial.</li>
 * </ul>
 */
public interface RegistrarMermaUseCase {

    MermaRegistrada registrar(RegistrarMermaCommand command);

    record RegistrarMermaCommand(Long tiendaId, Long divisionId, Long usuarioId, List<LineaCommand> lineas) {
    }

    record LineaCommand(String ean, String sku, Long motivoId, BigDecimal cantidad, String lote, String observacion) {
    }

    record MermaRegistrada(Long id, String codigo, String estado, BigDecimal costoTotal, int totalLineas) {
    }
}
