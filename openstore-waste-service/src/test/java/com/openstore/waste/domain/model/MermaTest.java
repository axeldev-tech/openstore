package com.openstore.waste.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.openstore.waste.domain.exception.MermaSinLineasException;
import com.openstore.waste.domain.exception.MotivoRechazoRequeridoException;
import com.openstore.waste.domain.exception.TransicionNoPermitidaException;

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

    private static final LocalDateTime DESPUES = AHORA.plusHours(1);

    private static Merma mermaEn(EstadoMerma estado) {
        return Merma.reconstituir(5L, "MER-2026-000005", 1L, 2L, estado, List.of(linea("6.9000", "2")), 7L, AHORA, 0);
    }

    @Test
    void validarPasaDeRegistradaAValidadaYAnotaElHistorial() {
        Merma merma = mermaEn(EstadoMerma.REGISTRADA);

        merma.validar(8L, "  Conforme  ", DESPUES);

        assertThat(merma.getEstado()).isEqualTo(EstadoMerma.VALIDADA);
        assertThat(merma.cambiosPendientes()).containsExactly(
                new CambioEstado(EstadoMerma.REGISTRADA, EstadoMerma.VALIDADA, 8L, "Conforme", DESPUES));
    }

    @Test
    void validarSinComentarioGuardaComentarioNulo() {
        Merma merma = mermaEn(EstadoMerma.REGISTRADA);

        merma.validar(8L, "   ", DESPUES);

        assertThat(merma.cambiosPendientes().getFirst().comentario()).isNull();
    }

    @Test
    void noSePuedeValidarDosVeces() {
        Merma merma = mermaEn(EstadoMerma.VALIDADA);

        assertThatThrownBy(() -> merma.validar(8L, null, DESPUES))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("VALIDADA");
        assertThat(merma.cambiosPendientes()).isEmpty();
    }

    @Test
    void aprobarExigeQueLaMermaEsteValidada() {
        Merma registrada = mermaEn(EstadoMerma.REGISTRADA);
        assertThatThrownBy(() -> registrada.aprobar(9L, DESPUES)).isInstanceOf(TransicionNoPermitidaException.class);

        Merma validada = mermaEn(EstadoMerma.VALIDADA);
        validada.aprobar(9L, DESPUES);
        assertThat(validada.getEstado()).isEqualTo(EstadoMerma.APROBADA);
        assertThat(validada.cambiosPendientes()).containsExactly(
                new CambioEstado(EstadoMerma.VALIDADA, EstadoMerma.APROBADA, 9L, null, DESPUES));
    }

    @Test
    void elSupervisorSoloRechazaMermasRegistradas() {
        Merma registrada = mermaEn(EstadoMerma.REGISTRADA);
        registrada.rechazarEnValidacion(8L, " Cantidad incorrecta ", DESPUES);
        assertThat(registrada.getEstado()).isEqualTo(EstadoMerma.RECHAZADA);
        assertThat(registrada.cambiosPendientes().getFirst().comentario()).isEqualTo("Cantidad incorrecta");

        Merma validada = mermaEn(EstadoMerma.VALIDADA);
        assertThatThrownBy(() -> validada.rechazarEnValidacion(8L, "x", DESPUES))
                .isInstanceOf(TransicionNoPermitidaException.class);
    }

    @Test
    void elJefeSoloRechazaMermasValidadas() {
        Merma validada = mermaEn(EstadoMerma.VALIDADA);
        validada.rechazarEnAprobacion(9L, "No corresponde", DESPUES);
        assertThat(validada.getEstado()).isEqualTo(EstadoMerma.RECHAZADA);

        Merma aprobada = mermaEn(EstadoMerma.APROBADA);
        assertThatThrownBy(() -> aprobada.rechazarEnAprobacion(9L, "x", DESPUES))
                .isInstanceOf(TransicionNoPermitidaException.class);
    }

    @Test
    void rechazarExigeMotivo() {
        Merma registrada = mermaEn(EstadoMerma.REGISTRADA);
        assertThatThrownBy(() -> registrada.rechazarEnValidacion(8L, " ", DESPUES))
                .isInstanceOf(MotivoRechazoRequeridoException.class);
        Merma validada = mermaEn(EstadoMerma.VALIDADA);
        assertThatThrownBy(() -> validada.rechazarEnAprobacion(9L, null, DESPUES))
                .isInstanceOf(MotivoRechazoRequeridoException.class);
        assertThat(registrada.getEstado()).isEqualTo(EstadoMerma.REGISTRADA);
    }

    @Test
    void confirmarCambiosVaciaLosPendientesYConservaLosDatos() {
        Merma merma = mermaEn(EstadoMerma.REGISTRADA);
        merma.validar(8L, null, DESPUES);

        merma.confirmarCambios();

        assertThat(merma.cambiosPendientes()).isEmpty();
        assertThat(merma.getId()).isEqualTo(5L);
        assertThat(merma.getVersion()).isZero();
        assertThat(merma.getDivisionId()).isEqualTo(2L);
        assertThat(merma.getRegistradoPor()).isEqualTo(7L);
        assertThat(merma.getFechaRegistro()).isEqualTo(AHORA);
    }
}
