package com.openstore.waste.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;
import com.openstore.waste.domain.exception.TransicionNoPermitidaException;
import com.openstore.waste.domain.model.EstadoMerma;
import com.openstore.waste.domain.model.LineaMerma;
import com.openstore.waste.domain.model.Merma;

@ExtendWith(MockitoExtension.class)
class ValidarMermaServiceTest {

    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 11, 9, 0);

    @Mock
    private MermaRepositoryPort mermas;

    private ValidarMermaService service;

    @BeforeEach
    void setUp() {
        service = new ValidarMermaService(mermas, Clock.fixed(Instant.parse("2026-12-11T14:00:00Z"), LIMA));
    }

    static Merma merma(Long tiendaId, EstadoMerma estado) {
        LineaMerma linea = new LineaMerma(4L, "300001", "Yogur fresa 1 L", 3L, new BigDecimal("2"), "UND",
                new BigDecimal("6.9000"), null, null);
        return Merma.reconstituir(20L, "MER-2026-000020", tiendaId, 3L, estado, List.of(linea), 7L, AHORA, 0);
    }

    @Test
    void validaYGuardaElCambioConLaFechaDelReloj() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(1L, EstadoMerma.REGISTRADA)));

        service.validar(20L, 8L, 1L, "Conforme");

        ArgumentCaptor<Merma> captor = ArgumentCaptor.forClass(Merma.class);
        verify(mermas).guardar(captor.capture());
        Merma guardada = captor.getValue();
        assertThat(guardada.getEstado()).isEqualTo(EstadoMerma.VALIDADA);
        assertThat(guardada.cambiosPendientes().getFirst().fecha()).isEqualTo(LocalDateTime.of(2026, 12, 11, 9, 0));
        assertThat(guardada.cambiosPendientes().getFirst().usuarioId()).isEqualTo(8L);
    }

    @Test
    void unaMermaDeOtraTiendaRespondeComoInexistente() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(2L, EstadoMerma.REGISTRADA)));

        assertThatThrownBy(() -> service.validar(20L, 8L, 1L, null)).isInstanceOf(MermaNoEncontradaException.class);
        verify(mermas, never()).guardar(any());
    }

    @Test
    void mermaInexistente() {
        when(mermas.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.rechazar(99L, 8L, 1L, "x")).isInstanceOf(MermaNoEncontradaException.class);
    }

    @Test
    void rechazaUnaMermaRegistrada() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(1L, EstadoMerma.REGISTRADA)));

        service.rechazar(20L, 8L, 1L, "Producto en buen estado");

        ArgumentCaptor<Merma> captor = ArgumentCaptor.forClass(Merma.class);
        verify(mermas).guardar(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoMerma.RECHAZADA);
        assertThat(captor.getValue().cambiosPendientes().getFirst().comentario()).isEqualTo("Producto en buen estado");
    }

    @Test
    void noRechazaUnaMermaYaValidada() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(1L, EstadoMerma.VALIDADA)));

        assertThatThrownBy(() -> service.rechazar(20L, 8L, 1L, "x")).isInstanceOf(TransicionNoPermitidaException.class);
        verify(mermas, never()).guardar(any());
    }
}
