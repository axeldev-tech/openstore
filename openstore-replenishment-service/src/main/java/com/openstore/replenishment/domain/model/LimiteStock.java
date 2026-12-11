package com.openstore.replenishment.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Representa los límites de stock de un producto por tienda.
 */
public record LimiteStock(
        Long tiendaId,
        Long productoId,
        BigDecimal minimo,
        BigDecimal maximo) {

    public LimiteStock {
        Objects.requireNonNull(tiendaId, "La tienda es obligatoria");
        Objects.requireNonNull(productoId, "El producto es obligatorio");

        if (minimo == null || minimo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El stock mínimo debe ser mayor o igual a cero");
        }

        if (maximo == null || maximo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El stock máximo debe ser mayor o igual a cero");
        }

        if (maximo.compareTo(minimo) < 0) {
            throw new IllegalArgumentException(
                    "El stock máximo debe ser mayor o igual al mínimo");
        }
    }
}