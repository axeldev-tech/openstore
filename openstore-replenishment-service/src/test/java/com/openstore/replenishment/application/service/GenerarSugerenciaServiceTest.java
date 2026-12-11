package com.openstore.replenishment.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.commons.error.BusinessRuleException;
import com.openstore.commons.error.NotFoundException;
import com.openstore.replenishment.application.port.out.LimiteStockRepositoryPort;
import com.openstore.replenishment.application.port.out.SolicitudReposicionRepositoryPort;
import com.openstore.replenishment.domain.model.LimiteStock;
import com.openstore.replenishment.domain.model.SolicitudReposicion;

@ExtendWith(MockitoExtension.class)
class GenerarSugerenciaServiceTest {

    @Mock
    private LimiteStockRepositoryPort limites;

    @Mock
    private SolicitudReposicionRepositoryPort solicitudes;

    private GenerarSugerenciaService service;

    @BeforeEach
    void setUp() {
        service = new GenerarSugerenciaService(limites, solicitudes);
    }

    @Test
    void registrarAlerta_creaSolicitudNueva() {

        when(limites.buscarPorTiendaYProducto(1L, 10L))
                .thenReturn(Optional.of(new LimiteStock(
                        1L, 10L,
                        BigDecimal.TEN,
                        BigDecimal.valueOf(100))));

        when(solicitudes.buscarSugeridaAbierta(1L))
                .thenReturn(Optional.empty());

        service.registrarAlerta(
                1L, 10L, BigDecimal.valueOf(5));

        ArgumentCaptor<SolicitudReposicion> captor =
                ArgumentCaptor.forClass(SolicitudReposicion.class);

        verify(solicitudes).guardar(captor.capture());

        SolicitudReposicion solicitud = captor.getValue();

        assertThat(solicitud.estado()).isEqualTo("SUGERIDA");
        assertThat(solicitud.detalles()).hasSize(1);

        assertThat(solicitud.detalles().get(0).cantidadSugerida())
                .isEqualByComparingTo("95");
    }

    @Test
    void registrarAlerta_actualizaSolicitudAbierta() {

        SolicitudReposicion existente =
                SolicitudReposicion.nuevaSugerida(
                        1L, 10L, BigDecimal.TEN, LocalDateTime.now());

        when(limites.buscarPorTiendaYProducto(1L, 10L))
                .thenReturn(Optional.of(new LimiteStock(
                        1L, 10L,
                        BigDecimal.TEN,
                        BigDecimal.valueOf(100))));

        when(solicitudes.buscarSugeridaAbierta(1L))
                .thenReturn(Optional.of(existente));

        service.registrarAlerta(
                1L, 10L, BigDecimal.valueOf(5));

        ArgumentCaptor<SolicitudReposicion> captor =
                ArgumentCaptor.forClass(SolicitudReposicion.class);

        verify(solicitudes).guardar(captor.capture());

        assertThat(captor.getValue().detalles().get(0).cantidadSugerida())
                .isEqualByComparingTo("95");
    }

    @Test
    void registrarAlerta_sinLimites_lanzaExcepcion() {

        when(limites.buscarPorTiendaYProducto(1L, 10L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                service.registrarAlerta(
                        1L, 10L, BigDecimal.valueOf(5)))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(solicitudes);
    }

    @Test
    void registrarAlerta_stockNoBajoMinimo_lanzaExcepcion() {

        when(limites.buscarPorTiendaYProducto(1L, 10L))
                .thenReturn(Optional.of(new LimiteStock(
                        1L, 10L,
                        BigDecimal.TEN,
                        BigDecimal.valueOf(100))));

        assertThatThrownBy(() ->
                service.registrarAlerta(
                        1L, 10L, BigDecimal.TEN))
                .isInstanceOf(BusinessRuleException.class);

        verifyNoInteractions(solicitudes);
    }

    @Test
    void registrarAlerta_stockNegativo_lanzaExcepcion() {

        assertThatThrownBy(() ->
                service.registrarAlerta(
                        1L, 10L, BigDecimal.valueOf(-1)))
                .isInstanceOf(BusinessRuleException.class);

        verifyNoInteractions(limites, solicitudes);
    }
}