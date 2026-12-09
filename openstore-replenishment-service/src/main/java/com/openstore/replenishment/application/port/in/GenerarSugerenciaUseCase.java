package com.openstore.replenishment.application.port.in;

import java.math.BigDecimal;

/**
 * HU08 – Solicitud de reposición sugerida. Responsable: Mario Andia.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: inventory-service avisa con POST /api/replenishment/alertas-stock cuando un producto queda bajo el mínimo.</li>
 *   <li>CA2: se agrega a la solicitud SUGERIDA abierta de la tienda (o se crea una nueva).</li>
 *   <li>CA3: cantidad sugerida = máximo − stock actual.</li>
 * </ul>
 * TODO(HU08): implementar dominio (SolicitudReposicion), servicio, adaptadores y tests.
 */
public interface GenerarSugerenciaUseCase {

    void registrarAlerta(Long tiendaId, Long productoId, BigDecimal stockActual);
}
