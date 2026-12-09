package com.openstore.waste.infrastructure.adapter.in.web;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST /api/waste/mermas. tiendaId y usuarioId NO vienen aquí: se toman del JWT. */
public record RegistrarMermaRequest(
        @NotNull Long divisionId,
        @NotEmpty @Size(max = 200) List<@Valid LineaRequest> lineas) {

    public record LineaRequest(
            @Size(max = 14) String ean,
            @Size(max = 20) String sku,
            @NotNull Long motivoId,
            @NotNull @Positive BigDecimal cantidad,
            @Size(max = 30) String lote,
            @Size(max = 250) String observacion) {

        @AssertTrue(message = "Debe indicar ean o sku")
        public boolean isProductoIdentificado() {
            return (ean != null && !ean.isBlank()) || (sku != null && !sku.isBlank());
        }
    }
}
