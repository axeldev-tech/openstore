package com.openstore.replenishment.infrastructure.adapter.in.web;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AlertaStockRequest(

        @NotNull
        @Positive
        Long tiendaId,

        @NotNull
        @Positive
        Long productoId,

        @NotNull
        @DecimalMin("0.0")
        @Digits(integer = 9, fraction = 3)
        BigDecimal stockActual

) {
}