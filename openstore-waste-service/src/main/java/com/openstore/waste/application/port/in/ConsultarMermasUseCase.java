package com.openstore.waste.application.port.in;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultas de la bandeja de mermas (HU04/HU05): listado por estado y detalle con sus líneas.
 * Solo devuelve mermas de la tienda del usuario.
 */
public interface ConsultarMermasUseCase {

    /** @param estado REGISTRADA, VALIDADA, APROBADA o RECHAZADA; null para todas. */
    List<MermaResumen> listar(Long tiendaId, String estado);

    MermaDetalle detalle(Long mermaId, Long tiendaId);

    record MermaResumen(Long id, String codigo, Long divisionId, String estado, BigDecimal costoTotal,
                        int totalLineas, Long registradoPor, LocalDateTime fechaRegistro) {
    }

    record MermaDetalle(Long id, String codigo, Long divisionId, String estado, BigDecimal costoTotal,
                        Long registradoPor, LocalDateTime fechaRegistro, List<LineaDetalle> lineas) {
    }

    record LineaDetalle(Long productoId, String sku, String descripcion, Long motivoId, BigDecimal cantidad,
                        String unidadMedida, BigDecimal costoUnitario, BigDecimal costo, String lote,
                        String observacion) {
    }
}
