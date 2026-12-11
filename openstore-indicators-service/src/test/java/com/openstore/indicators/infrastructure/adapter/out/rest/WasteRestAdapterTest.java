package com.openstore.indicators.infrastructure.adapter.out.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.indicators.application.port.in.ConsultarDashboardMermasUseCase.Dashboard;

class WasteRestAdapterTest {

    private static final String BASE = "http://waste.local";
    private static final String RESUMEN = """
            {"costoTotal":30.50,"cantidadMermas":4,"porcentajeAprobadas":75.00,
             "costoPorDivision":[{"etiqueta":"División 10","costo":23.50}],
             "costoPorMotivo":[{"etiqueta":"Vencido","costo":20.00},{"etiqueta":"Rotura","costo":10.50}]}
            """;

    private MockRestServiceServer server;
    private WasteRestAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        server = MockRestServiceServer.bindTo(builder).build();
        adapter = new WasteRestAdapter(builder.build());
    }

    @Test
    void pideElResumenConTodosLosParametrosYLoConvierteAlDashboard() {
        server.expect(requestTo(BASE + "/api/waste/mermas/resumen?tiendaId=1&desde=2026-12-01&hasta=2026-12-11"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(RESUMEN, MediaType.APPLICATION_JSON));

        Dashboard dashboard = adapter.obtenerResumen(1L, LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-11"));

        assertThat(dashboard.costoTotal()).isEqualByComparingTo("30.50");
        assertThat(dashboard.cantidadMermas()).isEqualTo(4);
        assertThat(dashboard.porcentajeAprobadas()).isEqualByComparingTo("75.00");
        assertThat(dashboard.costoPorDivision()).hasSize(1);
        assertThat(dashboard.costoPorMotivo()).extracting("etiqueta").containsExactly("Vencido", "Rotura");
        server.verify();
    }

    @Test
    void losParametrosNulosNoSeEnvian() {
        server.expect(requestTo(BASE + "/api/waste/mermas/resumen"))
                .andRespond(withSuccess(RESUMEN, MediaType.APPLICATION_JSON));

        Dashboard dashboard = adapter.obtenerResumen(null, null, null);

        assertThat(dashboard.cantidadMermas()).isEqualTo(4);
        server.verify();
    }

    @Test
    void siWasteServiceFallaSeInformaDependenciaNoDisponible() {
        server.expect(requestTo(BASE + "/api/waste/mermas/resumen?tiendaId=1"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> adapter.obtenerResumen(1L, null, null))
                .isInstanceOf(DependencyUnavailableException.class);
    }

    @Test
    void siWasteServiceRespondeSinCuerpoSeInformaDependenciaNoDisponible() {
        server.expect(requestTo(BASE + "/api/waste/mermas/resumen"))
                .andRespond(withSuccess());

        assertThatThrownBy(() -> adapter.obtenerResumen(null, null, null))
                .isInstanceOf(DependencyUnavailableException.class);
    }
}
