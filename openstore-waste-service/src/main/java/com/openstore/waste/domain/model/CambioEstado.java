package com.openstore.waste.domain.model;

import java.time.LocalDateTime;

/** Evento del historial de una merma (se persiste en merma_historial; lo consulta HU11). */
public record CambioEstado(EstadoMerma estadoAnterior, EstadoMerma estadoNuevo, Long usuarioId,
                           String comentario, LocalDateTime fecha) {
}
