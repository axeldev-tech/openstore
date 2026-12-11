package com.openstore.waste.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.waste.application.port.in.ConsultarResumenMermasUseCase.Item;
import com.openstore.waste.application.port.in.ConsultarResumenMermasUseCase.Resumen;
import com.openstore.waste.application.port.out.CatalogoPort;
import com.openstore.waste.application.port.out.CatalogoPort.MotivoInfo;
import com.openstore.waste.application.port.out.MermaResumenPort;
import com.openstore.waste.domain.model.EstadoMerma;
import com.openstore.waste.domain.model.LineaMerma;
import com.openstore.waste.domain.model.Merma;

@ExtendWith(MockitoExtension.class)
class ConsultarResumenMermasServiceTest {

    private static final LocalDateTime INICIO = LocalDateTime.parse("2026-12-01T00:00:00");
    private static final LocalDateTime FIN_EXCLUSIVO = LocalDateTime.parse("2026-12-12T00:00:00");
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-11T15:00:00Z"), ZoneId.of("America/Lima"));

    @Mock
    private MermaResumenPort mermas;
    @Mock
    private CatalogoPort catalogo;

    private ConsultarResumenMermasService service;

    @BeforeEach
    void setUp() {
        service = new ConsultarResumenMermasService(mermas, catalogo, RELOJ);
    }

    private static LineaMerma linea(Long motivoId, String cantidad, String costoUnitario) {
        return new LineaMerma(1L, "SKU", "Producto", motivoId, new BigDecimal(cantidad), "UND",
                new BigDecimal(costoUnitario), null, null);
    }

    private static Merma merma(long id, Long divisionId, EstadoMerma estado, LineaMerma... lineas) {
        return Merma.reconstituir(id, "MER-" + id, 1L, divisionId, estado, List.of(lineas), 7L,
                LocalDateTime.parse("2026-12-05T10:00:00"), 0);
    }

    /** 4 mermas: 3 aprobadas (13.50 + 10.00 + 7.00) y 1 rechazada de 100.00 que no debe contar en costos. */
    private List<Merma> mermasConocidas() {
        return List.of(
                merma(1, 10L, EstadoMerma.APROBADA, linea(100L, "2", "5.00"), linea(101L, "1", "3.50")),
                merma(2, 10L, EstadoMerma.APROBADA, linea(100L, "4", "2.50")),
                merma(3, 20L, EstadoMerma.APROBADA, linea(102L, "1", "7.00")),
                merma(4, 10L, EstadoMerma.RECHAZADA, linea(100L, "100", "1.00")));
    }

    @Test
    void calculaLosIndicadoresConDatosConocidos() {
        when(mermas.buscarEnPeriodo(1L, INICIO, FIN_EXCLUSIVO)).thenReturn(mermasConocidas());
        when(catalogo.motivosDeDivision(10L)).thenReturn(List.of(
                new MotivoInfo(100L, "VENCIDO", "Vencido", true), new MotivoInfo(101L, "EMPAQUE", "Empaque roto", false)));
        when(catalogo.motivosDeDivision(20L)).thenReturn(List.of(new MotivoInfo(102L, "ROTURA", "Rotura", false)));

        Resumen resumen = service.consultar(1L, null, null);

        assertThat(resumen.costoTotal()).isEqualTo(new BigDecimal("30.50"));
        assertThat(resumen.cantidadMermas()).isEqualTo(4);
        assertThat(resumen.porcentajeAprobadas()).isEqualTo(new BigDecimal("75.00"));
        assertThat(resumen.costoPorDivision()).containsExactly(
                new Item("División 10", new BigDecimal("23.50")),
                new Item("División 20", new BigDecimal("7.00")));
        assertThat(resumen.costoPorMotivo()).containsExactly(
                new Item("Vencido", new BigDecimal("20.00")),
                new Item("Rotura", new BigDecimal("7.00")),
                new Item("Empaque roto", new BigDecimal("3.50")));
    }

    @Test
    void sinFechasUsaElMesEnCursoHastaHoy() {
        when(mermas.buscarEnPeriodo(1L, INICIO, FIN_EXCLUSIVO)).thenReturn(List.of());

        Resumen resumen = service.consultar(1L, null, null);

        assertThat(resumen.cantidadMermas()).isZero();
        verify(mermas).buscarEnPeriodo(1L, INICIO, FIN_EXCLUSIVO);
    }

    @Test
    void laFechaHastaEsInclusiva() {
        when(mermas.buscarEnPeriodo(null, LocalDateTime.parse("2026-11-01T00:00:00"),
                LocalDateTime.parse("2026-12-01T00:00:00"))).thenReturn(List.of());

        Resumen resumen = service.consultar(null, LocalDate.parse("2026-11-01"), LocalDate.parse("2026-11-30"));

        assertThat(resumen.cantidadMermas()).isZero();
        verify(mermas).buscarEnPeriodo(null, LocalDateTime.parse("2026-11-01T00:00:00"),
                LocalDateTime.parse("2026-12-01T00:00:00"));
    }

    @Test
    void unPeriodoSinMermasDevuelveCerosSinConsultarElCatalogo() {
        when(mermas.buscarEnPeriodo(1L, INICIO, FIN_EXCLUSIVO)).thenReturn(List.of());

        Resumen resumen = service.consultar(1L, null, null);

        assertThat(resumen.costoTotal()).isEqualTo(new BigDecimal("0.00"));
        assertThat(resumen.cantidadMermas()).isZero();
        assertThat(resumen.porcentajeAprobadas()).isEqualTo(new BigDecimal("0.00"));
        assertThat(resumen.costoPorDivision()).isEmpty();
        assertThat(resumen.costoPorMotivo()).isEmpty();
        verifyNoInteractions(catalogo);
    }

    @Test
    void siSoloHayMermasNoAprobadasLosCostosSonCeroPeroSeCuentan() {
        when(mermas.buscarEnPeriodo(1L, INICIO, FIN_EXCLUSIVO)).thenReturn(List.of(
                merma(1, 10L, EstadoMerma.REGISTRADA, linea(100L, "2", "5.00")),
                merma(2, 10L, EstadoMerma.VALIDADA, linea(100L, "1", "5.00"))));

        Resumen resumen = service.consultar(1L, null, null);

        assertThat(resumen.cantidadMermas()).isEqualTo(2);
        assertThat(resumen.porcentajeAprobadas()).isEqualTo(new BigDecimal("0.00"));
        assertThat(resumen.costoTotal()).isEqualTo(new BigDecimal("0.00"));
        assertThat(resumen.costoPorMotivo()).isEmpty();
        verifyNoInteractions(catalogo);
    }

    @Test
    void siElCatalogoNoRespondeElDashboardSeEntregaConMotivosPorId() {
        when(mermas.buscarEnPeriodo(1L, INICIO, FIN_EXCLUSIVO)).thenReturn(List.of(
                merma(1, 10L, EstadoMerma.APROBADA, linea(100L, "2", "5.00"))));
        when(catalogo.motivosDeDivision(10L)).thenThrow(
                new DependencyUnavailableException("CATALOGO_NO_DISPONIBLE", "catalog-service no respondió",
                        new RuntimeException("timeout")));

        Resumen resumen = service.consultar(1L, null, null);

        assertThat(resumen.costoTotal()).isEqualTo(new BigDecimal("10.00"));
        assertThat(resumen.costoPorMotivo()).containsExactly(new Item("Motivo #100", new BigDecimal("10.00")));
    }

    @Test
    void elGerenteSinTiendaConsultaTodasLasTiendas() {
        when(mermas.buscarEnPeriodo(null, INICIO, FIN_EXCLUSIVO)).thenReturn(List.of());

        Resumen resumen = service.consultar(null, null, null);

        assertThat(resumen.cantidadMermas()).isZero();
        verify(mermas).buscarEnPeriodo(null, INICIO, FIN_EXCLUSIVO);
    }
}
