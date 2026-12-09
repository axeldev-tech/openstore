package com.openstore.waste.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.openstore.waste.domain.exception.CantidadInvalidaException;
import com.openstore.waste.domain.exception.LoteRequeridoException;

class LineaMermaTest {

    private static LineaMerma crear(String um, boolean admiteDecimales, boolean requiereLote, String cantidad, String lote) {
        return LineaMerma.crear(1L, "100001", "Producto", um, admiteDecimales, new BigDecimal("2.5000"),
                10L, requiereLote, new BigDecimal(cantidad), lote, null);
    }

    @Test
    void calculaElCostoConCuatroDecimales() {
        LineaMerma linea = crear("KG", true, false, "1.250", null);

        assertThat(linea.costo()).isEqualByComparingTo("3.1250");
    }

    @Test
    void unidadSinDecimalesRechazaCantidadDecimal() {
        assertThatThrownBy(() -> crear("UND", false, false, "1.5", null))
                .isInstanceOf(CantidadInvalidaException.class)
                .hasMessageContaining("no admite decimales");
    }

    @Test
    void unidadSinDecimalesAceptaEnteroConCerosDecimales() {
        assertThat(crear("UND", false, false, "3.000", null).cantidad()).isEqualByComparingTo("3");
    }

    @Test
    void cantidadCeroONegativaEsInvalida() {
        assertThatThrownBy(() -> crear("KG", true, false, "0", null)).isInstanceOf(CantidadInvalidaException.class);
        assertThatThrownBy(() -> crear("KG", true, false, "-1", null)).isInstanceOf(CantidadInvalidaException.class);
    }

    @Test
    void motivoQueExigeLoteRechazaLineaSinLote() {
        assertThatThrownBy(() -> crear("UND", false, true, "2", " ")).isInstanceOf(LoteRequeridoException.class);
    }

    @Test
    void motivoQueExigeLoteAceptaLineaConLote() {
        assertThat(crear("UND", false, true, "2", "L-2026-11").lote()).isEqualTo("L-2026-11");
    }
}
