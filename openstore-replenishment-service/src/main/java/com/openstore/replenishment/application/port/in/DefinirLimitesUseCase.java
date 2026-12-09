package com.openstore.replenishment.application.port.in;

import java.math.BigDecimal;

/**
 * HU07 – Mínimos y máximos por producto. Responsable: Mario Andia.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: solo el JEFE de la tienda define mínimo y máximo por producto.</li>
 *   <li>CA2: máximo ≥ mínimo y ambos ≥ 0 (400 si no).</li>
 *   <li>CA3: si ya existe, se actualiza (upsert por tienda + producto).</li>
 * </ul>
 * Endpoint: PUT /api/replenishment/limites.
 * TODO(HU07): implementar dominio, servicio, adaptador JPA, controlador y tests.
 */
public interface DefinirLimitesUseCase {

    void definir(Long tiendaId, Long productoId, BigDecimal minimo, BigDecimal maximo);
}
