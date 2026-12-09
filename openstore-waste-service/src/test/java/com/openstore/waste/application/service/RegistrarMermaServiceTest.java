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
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.waste.application.port.in.RegistrarMermaUseCase.LineaCommand;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.MermaRegistrada;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.RegistrarMermaCommand;
import com.openstore.waste.application.port.out.CatalogoPort;
import com.openstore.waste.application.port.out.CatalogoPort.MotivoInfo;
import com.openstore.waste.application.port.out.CatalogoPort.ProductoInfo;
import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaSinLineasException;
import com.openstore.waste.domain.exception.MotivoNoPermitidoException;
import com.openstore.waste.domain.exception.ProductoNoEncontradoException;
import com.openstore.waste.domain.model.Merma;

@ExtendWith(MockitoExtension.class)
class RegistrarMermaServiceTest {

    private static final ProductoInfo YOGUR =
            new ProductoInfo(4L, "300001", "Yogur fresa 1 L", "UND", false, new BigDecimal("6.9000"));
    private static final ProductoInfo PLATANO =
            new ProductoInfo(1L, "100001", "Plátano de seda x kg", "KG", true, new BigDecimal("2.5000"));
    private static final MotivoInfo VENCIDO = new MotivoInfo(1L, "VENCIDO", "Producto vencido", true);
    private static final MotivoInfo EMPAQUE = new MotivoInfo(3L, "EMPAQUE", "Empaque roto", false);

    @Mock
    private CatalogoPort catalogo;
    @Mock
    private MermaRepositoryPort mermas;

    private RegistrarMermaService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-07T15:00:00Z"), ZoneId.of("America/Lima"));
        service = new RegistrarMermaService(catalogo, mermas, clock);
    }

    @Test
    void registraLaMermaConTodasSusLineasEnUnaSolaOperacion() {
        when(catalogo.motivosDeDivision(3L)).thenReturn(List.of(VENCIDO, EMPAQUE));
        when(catalogo.buscarProducto("7750000000042", null)).thenReturn(YOGUR);
        when(catalogo.buscarProducto(null, "100001")).thenReturn(PLATANO);
        when(mermas.siguienteCodigo()).thenReturn("MER-2026-000001");
        when(mermas.guardar(any())).thenAnswer(inv -> {
            Merma m = inv.getArgument(0);
            m.asignarId(10L);
            return m;
        });

        MermaRegistrada resultado = service.registrar(new RegistrarMermaCommand(1L, 3L, 7L, List.of(
                new LineaCommand("7750000000042", null, 1L, new BigDecimal("2"), "L-01", null),
                new LineaCommand(null, "100001", 3L, new BigDecimal("1.5"), null, "Golpeado"))));

        assertThat(resultado.id()).isEqualTo(10L);
        assertThat(resultado.codigo()).isEqualTo("MER-2026-000001");
        assertThat(resultado.estado()).isEqualTo("REGISTRADA");
        assertThat(resultado.totalLineas()).isEqualTo(2);
        assertThat(resultado.costoTotal()).isEqualByComparingTo("17.5500");

        ArgumentCaptor<Merma> captor = ArgumentCaptor.forClass(Merma.class);
        verify(mermas).guardar(captor.capture());
        assertThat(captor.getValue().getTiendaId()).isEqualTo(1L);
        assertThat(captor.getValue().getRegistradoPor()).isEqualTo(7L);
    }

    @Test
    void motivoQueNoAplicaALaDivisionSeRechaza() {
        when(catalogo.motivosDeDivision(3L)).thenReturn(List.of(EMPAQUE));

        assertThatThrownBy(() -> service.registrar(new RegistrarMermaCommand(1L, 3L, 7L, List.of(
                new LineaCommand("7750000000042", null, 1L, BigDecimal.ONE, "L-01", null)))))
                .isInstanceOf(MotivoNoPermitidoException.class);
        verify(mermas, never()).guardar(any());
    }

    @Test
    void productoInexistenteNoGuardaNada() {
        when(catalogo.motivosDeDivision(3L)).thenReturn(List.of(EMPAQUE));
        when(catalogo.buscarProducto("000", null)).thenThrow(new ProductoNoEncontradoException("EAN 000"));

        assertThatThrownBy(() -> service.registrar(new RegistrarMermaCommand(1L, 3L, 7L, List.of(
                new LineaCommand("000", null, 3L, BigDecimal.ONE, null, null)))))
                .isInstanceOf(ProductoNoEncontradoException.class);
        verify(mermas, never()).guardar(any());
    }

    @Test
    void sinLineasSeRechazaSinConsultarElCatalogo() {
        assertThatThrownBy(() -> service.registrar(new RegistrarMermaCommand(1L, 3L, 7L, List.of())))
                .isInstanceOf(MermaSinLineasException.class);
        verify(catalogo, never()).motivosDeDivision(any());
    }
}
