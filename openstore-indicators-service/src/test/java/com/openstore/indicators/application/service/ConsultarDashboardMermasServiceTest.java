package com.openstore.indicators.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.indicators.application.port.in.ConsultarDashboardMermasUseCase.Dashboard;
import com.openstore.indicators.application.port.in.ConsultarDashboardMermasUseCase.Item;
import com.openstore.indicators.application.port.out.WastePort;

@ExtendWith(MockitoExtension.class)
class ConsultarDashboardMermasServiceTest {

    private static final LocalDate DESDE = LocalDate.parse("2026-12-01");
    private static final LocalDate HASTA = LocalDate.parse("2026-12-11");

    @Mock
    private WastePort waste;
    @InjectMocks
    private ConsultarDashboardMermasService service;

    @Test
    void devuelveElResumenQueEntregaWasteServiceSinAlterarlo() {
        Dashboard esperado = new Dashboard(new BigDecimal("30.50"), 4, new BigDecimal("75.00"),
                List.of(new Item("División 10", new BigDecimal("23.50"))),
                List.of(new Item("Vencido", new BigDecimal("20.00"))));
        when(waste.obtenerResumen(1L, DESDE, HASTA)).thenReturn(esperado);

        Dashboard dashboard = service.consultar(1L, DESDE, HASTA);

        assertThat(dashboard).isSameAs(esperado);
    }

    @Test
    void siWasteServiceNoEstaDisponibleElErrorSePropaga() {
        when(waste.obtenerResumen(1L, DESDE, HASTA)).thenThrow(
                new DependencyUnavailableException("WASTE_NO_DISPONIBLE", "waste-service no respondió", null));

        assertThatThrownBy(() -> service.consultar(1L, DESDE, HASTA)).isInstanceOf(DependencyUnavailableException.class);
    }
}
