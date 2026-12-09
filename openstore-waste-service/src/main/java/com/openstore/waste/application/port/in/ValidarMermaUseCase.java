package com.openstore.waste.application.port.in;

/**
 * HU04 – Validar merma. Responsable: Alex Tasilla.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: solo el rol SUPERVISOR de la tienda de la merma puede validar o rechazar.</li>
 *   <li>CA2: transición REGISTRADA → VALIDADA o REGISTRADA → RECHAZADA; cualquier otra responde 409.</li>
 *   <li>CA3: rechazar exige motivo (400 si falta).</li>
 *   <li>CA4: cada transición se guarda en merma_historial (usuario, fecha, comentario).</li>
 * </ul>
 * Endpoints: PATCH /api/waste/mermas/{id}/validar y PATCH /api/waste/mermas/{id}/rechazar.
 * TODO(HU04): agregar Merma.validar()/rechazar() en el dominio, el servicio, el controlador y los tests.
 */
public interface ValidarMermaUseCase {

    void validar(Long mermaId, Long usuarioId, Long tiendaId, String comentario);

    void rechazar(Long mermaId, Long usuarioId, Long tiendaId, String motivo);
}
