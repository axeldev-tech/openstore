package com.openstore.replenishment.application.port.in;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.openstore.replenishment.domain.model.SolicitudReposicion;

/**
 * HU09 – Aprobar, editar o anular la solicitud. Responsable: Mario Andia.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: solo el JEFE de la tienda gestiona sus solicitudes.</li>
 *   <li>CA2: la cantidad aprobada no puede superar (máximo − stock actual) (400 si la supera).</li>
 *   <li>CA3: estados: SUGERIDA → APROBADA o SUGERIDA → ANULADA.</li>
 * </ul>
 * Endpoints: GET /api/replenishment/solicitudes, PATCH /api/replenishment/solicitudes/{id}.
 * TODO(HU09): implementar.
 */
public interface GestionarSolicitudUseCase {

    List<SolicitudReposicion> listar(Long tiendaId);

    void aprobar(
            Long solicitudId,
            Long tiendaId,
            Long usuarioId,
            Map<Long, BigDecimal> cantidadesPorProducto);

    void anular(
            Long solicitudId,
            Long tiendaId,
            Long usuarioId,
            String motivo);
}
