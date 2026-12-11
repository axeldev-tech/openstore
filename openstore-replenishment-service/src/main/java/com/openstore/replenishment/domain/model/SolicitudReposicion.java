
package com.openstore.replenishment.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public record SolicitudReposicion(
        Long id,
        Long tiendaId,
        String estado,
        String origen,
        Long creadoPor,
        LocalDateTime fechaCreacion,
        Long gestionadoPor,
        LocalDateTime fechaGestion,
        String motivoAnulacion,
        List<Detalle> detalles) {

    public SolicitudReposicion {
        detalles = detalles == null ? List.of() : List.copyOf(detalles);
    }

    public SolicitudReposicion(
            Long id, Long tiendaId, String estado, String origen,
            Long creadoPor, LocalDateTime fechaCreacion,
            List<Detalle> detalles) {
        this(id, tiendaId, estado, origen, creadoPor, fechaCreacion,
                null, null, null, detalles);
    }

    public static SolicitudReposicion nuevaSugerida(
            Long tiendaId, Long productoId,
            BigDecimal cantidad, LocalDateTime fecha) {

        return new SolicitudReposicion(
                null, tiendaId, "SUGERIDA", "ALERTA_STOCK",
                null, fecha, null, null, null,
                List.of(new Detalle(null, productoId, cantidad, null, null))
        );
    }

    public SolicitudReposicion agregarOActualizarDetalle(
            Long productoId, BigDecimal cantidad) {

        validarSugerida();

        List<Detalle> nuevos = new ArrayList<>(detalles);

        for (int i = 0; i < nuevos.size(); i++) {
            Detalle detalle = nuevos.get(i);

            if (detalle.productoId().equals(productoId)) {
                nuevos.set(i, new Detalle(
                        detalle.id(), productoId, cantidad,
                        detalle.cantidadAprobada(),
                        detalle.cantidadRecibida()));

                return copiar(nuevos);
            }
        }

        nuevos.add(new Detalle(
                null, productoId, cantidad, null, null));

        return copiar(nuevos);
    }

    public SolicitudReposicion aprobar(
            Map<Long, BigDecimal> cantidades,
            Long usuarioId,
            LocalDateTime fecha) {

        validarSugerida();

        if (cantidades == null || cantidades.size() != detalles.size()) {
            throw new IllegalArgumentException(
                    "Debe indicar una cantidad para cada producto");
        }

        List<Detalle> nuevos = detalles.stream().map(detalle -> {

            BigDecimal cantidad = cantidades.get(detalle.productoId());

            if (cantidad == null || cantidad.signum() < 0) {
                throw new IllegalArgumentException(
                        "La cantidad aprobada no puede ser negativa ni nula");
            }

            if (cantidad.compareTo(detalle.cantidadSugerida()) > 0) {
                throw new IllegalArgumentException(
                        "La cantidad aprobada supera el máximo permitido");
            }

            return new Detalle(
                    detalle.id(),
                    detalle.productoId(),
                    detalle.cantidadSugerida(),
                    cantidad,
                    detalle.cantidadRecibida());

        }).toList();

        return new SolicitudReposicion(
                id, tiendaId, "APROBADA", origen,
                creadoPor, fechaCreacion,
                usuarioId, fecha, null, nuevos);
    }

    public SolicitudReposicion anular(
            Long usuarioId, String motivo, LocalDateTime fecha) {

        validarSugerida();

        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException(
                    "El motivo de anulación es obligatorio");
        }

        return new SolicitudReposicion(
                id, tiendaId, "ANULADA", origen,
                creadoPor, fechaCreacion,
                usuarioId, fecha, motivo.trim(), detalles);
    }

    private void validarSugerida() {
        if (!"SUGERIDA".equals(estado)) {
            throw new IllegalStateException(
                    "Solo se pueden gestionar solicitudes SUGERIDAS");
        }
    }

    private SolicitudReposicion copiar(List<Detalle> nuevos) {
        return new SolicitudReposicion(
                id, tiendaId, estado, origen, creadoPor,
                fechaCreacion, gestionadoPor, fechaGestion,
                motivoAnulacion, nuevos);
    }

    public record Detalle(
            Long id,
            Long productoId,
            BigDecimal cantidadSugerida,
            BigDecimal cantidadAprobada,
            BigDecimal cantidadRecibida) {
    }
}
