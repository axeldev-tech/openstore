package com.openstore.replenishment.infrastructure.adapter.in.web;

import java.math.BigDecimal;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Datos para definir los límites de stock.
 */
public record LimiteStockRequest(

        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @NotNull(message = "El stock mínimo es obligatorio")
        @DecimalMin(value = "0.0", message = "El stock mínimo debe ser mayor o igual a cero")
        BigDecimal minimo,

        @NotNull(message = "El stock máximo es obligatorio")
        @DecimalMin(value = "0.0", message = "El stock máximo debe ser mayor o igual a cero")
        BigDecimal maximo

) {

    @AssertTrue(message = "El stock máximo debe ser mayor o igual al mínimo")
    public boolean isMaximoValido() {
        return minimo == null || maximo == null
                || maximo.compareTo(minimo) >= 0;
    }
}