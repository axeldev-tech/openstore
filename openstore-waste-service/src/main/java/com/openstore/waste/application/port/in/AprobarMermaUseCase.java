package com.openstore.waste.application.port.in;

/**
 * HU05 – Aprobar merma y descontar stock. Responsable: Alex Tasilla.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: solo el rol JEFE de la tienda puede aprobar; la merma debe estar VALIDADA.</li>
 *   <li>CA2: al aprobar se envía a inventory-service un movimiento por línea
 *       (POST /api/inventory/stock/movimientos, referencia = código de la merma).</li>
 *   <li>CA3: si inventory-service no responde, se devuelve 503 y la merma sigue VALIDADA (sin cambios parciales).</li>
 *   <li>CA4: reintentar con la misma referencia no duplica el descuento (idempotencia en inventory).</li>
 * </ul>
 * TODO(HU05): implementar usando InventarioPort; primero llamar a inventario y luego cambiar el estado.
 */
public interface AprobarMermaUseCase {

    void aprobar(Long mermaId, Long usuarioId, Long tiendaId);

    void rechazar(Long mermaId, Long usuarioId, Long tiendaId, String motivo);
}
