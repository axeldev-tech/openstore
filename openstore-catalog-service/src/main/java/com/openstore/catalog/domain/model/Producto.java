package com.openstore.catalog.domain.model;

import java.math.BigDecimal;

/** Producto del catálogo con su unidad de medida. */
public record Producto(Long id, String sku, String descripcion, String unidadMedida, boolean admiteDecimales,
                       BigDecimal costoUnitario) {
}
