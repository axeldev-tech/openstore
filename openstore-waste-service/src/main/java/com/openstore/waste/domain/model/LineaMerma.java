package com.openstore.waste.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.openstore.waste.domain.exception.CantidadInvalidaException;
import com.openstore.waste.domain.exception.LoteRequeridoException;

/**
 * Línea de una merma: un producto, su motivo y la cantidad.
 * Guarda una copia (snapshot) de los datos del producto al momento del registro: si el catálogo
 * cambia después, la merma conserva la descripción y el costo con que se registró.
 */
public record LineaMerma(Long productoId, String sku, String descripcion, Long motivoId, BigDecimal cantidad,
                         String unidadMedida, BigDecimal costoUnitario, String lote, String observacion) {

    public LineaMerma {
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new CantidadInvalidaException(sku, "debe ser mayor que cero");
        }
    }

    /**
     * Crea la línea aplicando las reglas que dependen del catálogo.
     *
     * @param admiteDecimales si la unidad de medida admite decimales (KG sí, UND no)
     * @param requiereLote    si el motivo exige lote (por ejemplo, VENCIDO)
     */
    public static LineaMerma crear(Long productoId, String sku, String descripcion, String unidadMedida,
                                   boolean admiteDecimales, BigDecimal costoUnitario, Long motivoId,
                                   boolean requiereLote, BigDecimal cantidad, String lote, String observacion) {
        if (cantidad != null && !admiteDecimales && cantidad.stripTrailingZeros().scale() > 0) {
            throw new CantidadInvalidaException(sku, "la unidad " + unidadMedida + " no admite decimales");
        }
        if (requiereLote && (lote == null || lote.isBlank())) {
            throw new LoteRequeridoException(sku);
        }
        return new LineaMerma(productoId, sku, descripcion, motivoId, cantidad, unidadMedida, costoUnitario,
                lote, observacion);
    }

    public BigDecimal costo() {
        return costoUnitario.multiply(cantidad).setScale(4, RoundingMode.HALF_UP);
    }
}
