package com.openstore.waste.application.service;

import static com.openstore.waste.application.service.ValidarMermaServiceTest.merma;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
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
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.waste.application.port.out.InventarioPort;
import com.openstore.waste.application.port.out.InventarioPort.LineaDescuento;
import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;
import com.openstore.waste.domain.exception.TransicionNoPermitidaException;
import com.openstore.waste.domain.model.EstadoMerma;
import com.openstore.waste.domain.model.LineaMerma;
import com.openstore.waste.domain.model.Merma;

@ExtendWith(MockitoExtension.class)
class AprobarMermaServiceTest {

    @Mock
    private MermaRepositoryPort mermas;
    @Mock
    private InventarioPort inventario;

    private AprobarMermaService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-11T15:00:00Z"), ZoneId.of("America/Lima"));
        service = new AprobarMermaService(mermas, inventario, clock);
    }

    @Test
    void descuentaElStockYLuegoGuardaLaMermaAprobada() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(1L, EstadoMerma.VALIDADA)));

        service.aprobar(20L, 9L, 1L);

        InOrder orden = inOrder(inventario, mermas);
        orden.verify(inventario).descontarStock(1L, "MER-2026-000020",
                List.of(new LineaDescuento(4L, new BigDecimal("2"))));
        ArgumentCaptor<Merma> captor = ArgumentCaptor.forClass(Merma.class);
        orden.verify(mermas).guardar(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoMerma.APROBADA);
    }

    @Test
    void siInventarioNoRespondeLaMermaNoSeGuarda() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(1L, EstadoMerma.VALIDADA)));
        doThrow(new DependencyUnavailableException("INVENTARIO_NO_DISPONIBLE", "caído", null))
                .when(inventario).descontarStock(anyLong(), anyString(), anyList());

        assertThatThrownBy(() -> service.aprobar(20L, 9L, 1L)).isInstanceOf(DependencyUnavailableException.class);
        verify(mermas, never()).guardar(any());
    }

    @Test
    void noLlamaAInventarioSiLaMermaNoEstaValidada() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(1L, EstadoMerma.REGISTRADA)));

        assertThatThrownBy(() -> service.aprobar(20L, 9L, 1L)).isInstanceOf(TransicionNoPermitidaException.class);
        verify(inventario, never()).descontarStock(anyLong(), anyString(), anyList());
    }

    @Test
    void noApruebaMermasDeOtraTienda() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(2L, EstadoMerma.VALIDADA)));

        assertThatThrownBy(() -> service.aprobar(20L, 9L, 1L)).isInstanceOf(MermaNoEncontradaException.class);
        verify(inventario, never()).descontarStock(anyLong(), anyString(), anyList());
    }

    @Test
    void elJefeRechazaUnaMermaValidadaSinTocarInventario() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(1L, EstadoMerma.VALIDADA)));

        service.rechazar(20L, 9L, 1L, "No corresponde");

        ArgumentCaptor<Merma> captor = ArgumentCaptor.forClass(Merma.class);
        verify(mermas).guardar(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoMerma.RECHAZADA);
        verify(inventario, never()).descontarStock(anyLong(), anyString(), anyList());
    }

    @Test
    void agrupaLasLineasDelMismoProducto() {
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 11, 9, 0);
        List<LineaMerma> lineas = List.of(
                new LineaMerma(4L, "300001", "Yogur", 3L, new BigDecimal("2"), "UND", BigDecimal.ONE, null, null),
                new LineaMerma(1L, "100001", "Plátano", 2L, new BigDecimal("1.5"), "KG", BigDecimal.ONE, null, null),
                new LineaMerma(4L, "300001", "Yogur", 1L, new BigDecimal("1"), "UND", BigDecimal.ONE, "L-1", null));
        Merma merma = Merma.reconstituir(1L, "MER-2026-000001", 1L, 3L, EstadoMerma.VALIDADA, lineas, 7L, ahora, 0);

        assertThat(AprobarMermaService.agruparPorProducto(merma.getLineas())).containsExactly(
                new LineaDescuento(4L, new BigDecimal("3")),
                new LineaDescuento(1L, new BigDecimal("1.5")));
    }
}
