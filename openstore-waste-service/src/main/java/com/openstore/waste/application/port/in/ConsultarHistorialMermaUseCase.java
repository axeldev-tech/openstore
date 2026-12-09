package com.openstore.waste.application.port.in;

import java.time.LocalDateTime;
import java.util.List;

/**
 * HU11 – Historial de estados de una merma. Responsable: Angel Esteban.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: GET /api/waste/mermas/{id}/historial devuelve las transiciones en orden cronológico
 *       (estado anterior, estado nuevo, usuario, fecha y comentario).</li>
 *   <li>CA2: solo usuarios de la tienda de la merma (si no, 404 para no revelar que existe).</li>
 *   <li>CA3: el frontend lo muestra como línea de tiempo en el detalle de la merma.</li>
 * </ul>
 * TODO(HU11): implementar con una consulta a merma_historial ordenada por fecha.
 */
public interface ConsultarHistorialMermaUseCase {

    List<EventoHistorial> consultar(Long mermaId, Long tiendaId);

    record EventoHistorial(String estadoAnterior, String estadoNuevo, Long usuarioId,
                           String comentario, LocalDateTime fecha) {
    }
}
