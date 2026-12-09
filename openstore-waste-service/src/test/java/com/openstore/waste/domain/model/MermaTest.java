package com.openstore.waste.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.openstore.waste.domain.exception.MermaSinLineasException;

class MermaTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 7, 10, 30);

    private static LineaMerma linea(String costo, String cantidad) {
        return new LineaMerma(1L, "100001", "Producto", 10L, new BigDecimal(cantidad), "UND",
                new BigDecimal(costo), null, null);
    }

    @Test
    void registrarDejaLaMermaEnEstadoRegistradaConHistorial() {
        Merma merma = Merma.registrar("MER-2026-000001", 1L, 2L, 7L, List.of(linea("6.9000", "2")), AHORA);

        assertThat(merma.getEstado()).isEqualTo(EstadoMerma.REGISTRADA);
        assertThat(merma.cambiosPendientes())
                .containsExactly(new CambioEstado(null, EstadoMerma.REGISTRADA, 7L, null, AHORA));
    }

    @Test
    void costoTotalSumaTodasLasLineas() {
        Merma merma = Merma.registrar("MER-2026-000001", 1L, 2L, 7L,
                List.of(linea("6.9000", "2"), linea("0.2500", "10")), AHORA);

        assertThat(merma.costoTotal()).isEqualByComparingTo("16.3000");
    }

    @Test
    void noSePuedeRegistrarSinLineas() {
        assertThatThrownBy(() -> Merma.registrar("MER-2026-000001", 1L, 2L, 7L, List.of(), AHORA))
                .isInstanceOf(MermaSinLineasException.class);
    }

    @Test
    void asignarIdLimpiaLosCambiosPendientes() {
        Merma merma = Merma.registrar("MER-2026-000001", 1L, 2L, 7L, List.of(linea("1", "1")), AHORA);

        merma.asignarId(99L);

        assertThat(merma.getId()).isEqualTo(99L);
        assertThat(merma.cambiosPendientes()).isEmpty();
        assertThat(merma.perteneceA(1L)).isTrue();
        assertThat(merma.perteneceA(2L)).isFalse();
    }
}
