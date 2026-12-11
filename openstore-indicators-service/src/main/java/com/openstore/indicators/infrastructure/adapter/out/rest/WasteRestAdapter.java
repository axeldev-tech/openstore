package com.openstore.indicators.infrastructure.adapter.out.rest;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.commons.web.RestClientFactory;
import com.openstore.indicators.application.port.in.ConsultarDashboardMermasUseCase.Dashboard;
import com.openstore.indicators.application.port.out.WastePort;

/**
 * Adaptador de salida hacia waste-service (GET /api/waste/mermas/resumen), con timeout y un reintento.
 * Los parámetros opcionales que vienen nulos no se envían.
 */
@Component
public class WasteRestAdapter implements WastePort {

    private final RestClient client;

    public WasteRestAdapter(@Qualifier("wasteRestClient") RestClient client) {
        this.client = client;
    }

    @Override
    public Dashboard obtenerResumen(Long tiendaId, LocalDate desde, LocalDate hasta) {
        try {
            Dashboard dashboard = RestClientFactory.withOneRetry(() -> client.get()
                    .uri(uri -> {
                        uri.path("/api/waste/mermas/resumen");
                        if (tiendaId != null) {
                            uri.queryParam("tiendaId", tiendaId);
                        }
                        if (desde != null) {
                            uri.queryParam("desde", desde);
                        }
                        if (hasta != null) {
                            uri.queryParam("hasta", hasta);
                        }
                        return uri.build();
                    })
                    .retrieve()
                    .body(Dashboard.class));
            if (dashboard == null) {
                throw new DependencyUnavailableException("WASTE_NO_DISPONIBLE", "waste-service respondió sin datos", null);
            }
            return dashboard;
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("WASTE_NO_DISPONIBLE", "waste-service no respondió", e);
        }
    }
}
