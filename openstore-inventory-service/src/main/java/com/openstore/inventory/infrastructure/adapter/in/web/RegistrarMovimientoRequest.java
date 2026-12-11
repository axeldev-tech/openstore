package com.openstore.inventory.infrastructure.adapter.in.web;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST /api/inventory/stock/movimientos (contrato con waste-service, HU05). */
public record RegistrarMovimientoRequest(
        @NotNull Long tiendaId,
        @NotBlank String tipo,
        @NotBlank @Size(max = 60) String referencia,
        @NotEmpty @Size(max = 200) List<@Valid LineaRequest> lineas) {

    public record LineaRequest(@NotNull Long productoId, @NotNull @Positive BigDecimal cantidad) {
    }
}
