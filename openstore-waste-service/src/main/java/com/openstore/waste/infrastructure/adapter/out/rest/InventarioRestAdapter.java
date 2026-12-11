package com.openstore.waste.infrastructure.adapter.out.rest;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.openstore.commons.error.BusinessRuleException;
import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.commons.web.RestClientFactory;
import com.openstore.waste.application.port.out.InventarioPort;

/**
 * Adaptador de salida hacia inventory-service (HU05). Reenvía el JWT del usuario (RestClientFactory),
 * con timeout y un reintento: reintentar es seguro porque inventory es idempotente por referencia.
 */
@Component
public class InventarioRestAdapter implements InventarioPort {

    static final String TIPO_MERMA = "MERMA";

    private final RestClient client;

    public InventarioRestAdapter(@Qualifier("inventoryRestClient") RestClient client) {
        this.client = client;
    }

    @Override
    public void descontarStock(Long tiendaId, String referencia, List<LineaDescuento> lineas) {
        MovimientoRequest body = new MovimientoRequest(tiendaId, TIPO_MERMA, referencia,
                lineas.stream().map(l -> new LineaRequest(l.productoId(), l.cantidad())).toList());
        try {
            RestClientFactory.withOneRetry(() -> client.post()
                    .uri("/api/inventory/stock/movimientos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity());
        } catch (HttpClientErrorException e) {
            // 4xx: inventory rechazó los datos; reintentar no lo arregla
            throw new BusinessRuleException("INVENTARIO_RECHAZO",
                    "inventory-service rechazó el movimiento (" + e.getStatusCode().value() + ")");
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("INVENTARIO_NO_DISPONIBLE",
                    "inventory-service no respondió; la merma sigue VALIDADA", e);
        }
    }

    record MovimientoRequest(Long tiendaId, String tipo, String referencia, List<LineaRequest> lineas) {
    }

    record LineaRequest(Long productoId, BigDecimal cantidad) {
    }
}
