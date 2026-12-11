
package com.openstore.replenishment.infrastructure.adapter.in.web;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.openstore.replenishment.domain.model.SolicitudReposicion;

public record SolicitudReposicionResponse(
        Long id,
        Long tiendaId,
        String estado,
        String origen,
        LocalDateTime fechaCreacion,
        Long gestionadoPor,
        LocalDateTime fechaGestion,
        String motivoAnulacion,
        List<DetalleResponse> detalles) {

    public static SolicitudReposicionResponse desde(
            SolicitudReposicion solicitud) {

        List<DetalleResponse> detalles = solicitud.detalles().stream()
                .map(d -> new DetalleResponse(
                        d.productoId(),
                        d.cantidadSugerida(),
                        d.cantidadAprobada(),
                        d.cantidadRecibida()))
                .toList();

        return new SolicitudReposicionResponse(
                solicitud.id(),
                solicitud.tiendaId(),
                solicitud.estado(),
                solicitud.origen(),
                solicitud.fechaCreacion(),
                solicitud.gestionadoPor(),
                solicitud.fechaGestion(),
                solicitud.motivoAnulacion(),
                detalles);
    }

    public record DetalleResponse(
            Long productoId,
            BigDecimal cantidadSugerida,
            BigDecimal cantidadAprobada,
            BigDecimal cantidadRecibida) {
    }
}
