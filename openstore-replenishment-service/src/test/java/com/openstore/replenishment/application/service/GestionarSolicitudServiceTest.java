
package com.openstore.replenishment.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.openstore.commons.error.InvalidStateException;
import com.openstore.replenishment.application.port.out.SolicitudReposicionRepositoryPort;
import com.openstore.replenishment.domain.model.SolicitudReposicion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class GestionarSolicitudServiceTest {

    @Mock
    private SolicitudReposicionRepositoryPort repository;

    private GestionarSolicitudService service;

    @BeforeEach
    void setUp() {
        service = new GestionarSolicitudService(repository);
    }

    private SolicitudReposicion solicitudSugerida() {
        return new SolicitudReposicion(
                1L,
                10L,
                "SUGERIDA",
                "ALERTA_STOCK",
                null,
                LocalDateTime.now(),
                List.of(new SolicitudReposicion.Detalle(
                        1L,
                        20L,
                        BigDecimal.valueOf(95),
                        null,
                        null))
        );
    }

    @Test
    void aprobar_conCantidadValida_actualizaSolicitud() {

        when(repository.buscarPorIdYTienda(1L, 10L))
                .thenReturn(Optional.of(solicitudSugerida()));

        service.aprobar(
                1L, 10L, 100L,
                Map.of(20L, BigDecimal.valueOf(90)));

        ArgumentCaptor<SolicitudReposicion> captor =
                ArgumentCaptor.forClass(SolicitudReposicion.class);

        verify(repository).guardar(captor.capture());

        assertThat(captor.getValue().estado()).isEqualTo("APROBADA");
        assertThat(captor.getValue().gestionadoPor()).isEqualTo(100L);
        assertThat(captor.getValue().detalles().get(0).cantidadAprobada())
                .isEqualByComparingTo("90");
    }

    @Test
    void aprobar_cantidadMayorALaSugerida_rechazaSolicitud() {

        when(repository.buscarPorIdYTienda(1L, 10L))
                .thenReturn(Optional.of(solicitudSugerida()));

        assertThatThrownBy(() ->
                service.aprobar(
                        1L, 10L, 100L,
                        Map.of(20L, BigDecimal.valueOf(100))))
                .isInstanceOf(ResponseStatusException.class);

        verify(repository, never()).guardar(any());
    }

    @Test
    void aprobar_solicitudYaGestionada_lanzaExcepcion() {

        SolicitudReposicion aprobada = new SolicitudReposicion(
                1L, 10L, "APROBADA", "ALERTA_STOCK",
                null, LocalDateTime.now(),
                List.of());

        when(repository.buscarPorIdYTienda(1L, 10L))
                .thenReturn(Optional.of(aprobada));

        assertThatThrownBy(() ->
                service.aprobar(
                        1L, 10L, 100L,
                        Map.of(20L, BigDecimal.TEN)))
                .isInstanceOf(InvalidStateException.class);

        verify(repository, never()).guardar(any());
    }

    @Test
    void anular_conMotivoValido_actualizaSolicitud() {

        when(repository.buscarPorIdYTienda(1L, 10L))
                .thenReturn(Optional.of(solicitudSugerida()));

        service.anular(1L, 10L, 100L, "Error en la solicitud");

        ArgumentCaptor<SolicitudReposicion> captor =
                ArgumentCaptor.forClass(SolicitudReposicion.class);

        verify(repository).guardar(captor.capture());

        assertThat(captor.getValue().estado()).isEqualTo("ANULADA");
        assertThat(captor.getValue().motivoAnulacion())
                .isEqualTo("Error en la solicitud");
        assertThat(captor.getValue().gestionadoPor()).isEqualTo(100L);
    }

    @Test
    void listar_devuelveSolicitudesDeLaTienda() {

        when(repository.listarPorTienda(10L))
                .thenReturn(List.of(solicitudSugerida()));

        List<SolicitudReposicion> resultado = service.listar(10L);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).estado()).isEqualTo("SUGERIDA");
    }
}
