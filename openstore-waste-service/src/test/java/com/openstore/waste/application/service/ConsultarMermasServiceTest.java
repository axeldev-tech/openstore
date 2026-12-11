package com.openstore.waste.application.service;

import static com.openstore.waste.application.service.ValidarMermaServiceTest.merma;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.commons.error.BusinessRuleException;
import com.openstore.waste.application.port.in.ConsultarMermasUseCase.MermaDetalle;
import com.openstore.waste.application.port.in.ConsultarMermasUseCase.MermaResumen;
import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;
import com.openstore.waste.domain.model.EstadoMerma;

@ExtendWith(MockitoExtension.class)
class ConsultarMermasServiceTest {

    @Mock
    private MermaRepositoryPort mermas;

    private ConsultarMermasService service;

    @BeforeEach
    void setUp() {
        service = new ConsultarMermasService(mermas);
    }

    @Test
    void listaPorEstadoSinImportarMayusculas() {
        when(mermas.buscarPorTienda(1L, EstadoMerma.REGISTRADA)).thenReturn(List.of(merma(1L, EstadoMerma.REGISTRADA)));

        List<MermaResumen> resultado = service.listar(1L, " registrada ");

        assertThat(resultado).singleElement().satisfies(r -> {
            assertThat(r.codigo()).isEqualTo("MER-2026-000020");
            assertThat(r.estado()).isEqualTo("REGISTRADA");
            assertThat(r.totalLineas()).isEqualTo(1);
            assertThat(r.costoTotal()).isEqualByComparingTo("13.8");
        });
    }

    @Test
    void sinEstadoListaTodas() {
        when(mermas.buscarPorTienda(1L, null)).thenReturn(List.of());

        assertThat(service.listar(1L, null)).isEmpty();
        assertThat(service.listar(1L, "")).isEmpty();
    }

    @Test
    void estadoDesconocidoEsUnErrorDeNegocio() {
        assertThatThrownBy(() -> service.listar(1L, "PENDIENTE")).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void detalleIncluyeLasLineasConSuCosto() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(1L, EstadoMerma.VALIDADA)));

        MermaDetalle detalle = service.detalle(20L, 1L);

        assertThat(detalle.estado()).isEqualTo("VALIDADA");
        assertThat(detalle.lineas()).singleElement().satisfies(l -> {
            assertThat(l.productoId()).isEqualTo(4L);
            assertThat(l.costo()).isEqualByComparingTo("13.8");
        });
    }

    @Test
    void detalleDeOtraTiendaNoSeMuestra() {
        when(mermas.buscarPorId(20L)).thenReturn(Optional.of(merma(2L, EstadoMerma.VALIDADA)));

        assertThatThrownBy(() -> service.detalle(20L, 1L)).isInstanceOf(MermaNoEncontradaException.class);
    }
}
