package com.openstore.waste.infrastructure.adapter.out.rest;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.commons.web.RestClientFactory;
import com.openstore.waste.application.port.out.CatalogoPort;
import com.openstore.waste.domain.exception.ProductoNoEncontradoException;

/** Adaptador de salida hacia catalog-service (GET /api/catalog/...), con timeout y un reintento. */
@Component
public class CatalogoRestAdapter implements CatalogoPort {

    private final RestClient client;

    public CatalogoRestAdapter(@Qualifier("catalogRestClient") RestClient client) {
        this.client = client;
    }

    @Override
    public ProductoInfo buscarProducto(String ean, String sku) {
        boolean porEan = StringUtils.hasText(ean);
        String identificador = porEan ? "EAN " + ean : "SKU " + sku;
        try {
            ProductoResponse r = RestClientFactory.withOneRetry(() -> client.get()
                    .uri(uri -> porEan
                            ? uri.path("/api/catalog/productos").queryParam("ean", ean).build()
                            : uri.path("/api/catalog/productos").queryParam("sku", sku).build())
                    .retrieve()
                    .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(), (req, res) -> {
                        throw new ProductoNoEncontradoException(identificador);
                    })
                    .body(ProductoResponse.class));
            return new ProductoInfo(r.id(), r.sku(), r.descripcion(), r.unidadMedida(), r.admiteDecimales(), r.costoUnitario());
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("CATALOGO_NO_DISPONIBLE", "catalog-service no respondió", e);
        }
    }

    @Override
    public List<MotivoInfo> motivosDeDivision(Long divisionId) {
        try {
            List<MotivoResponse> motivos = RestClientFactory.withOneRetry(() -> client.get()
                    .uri("/api/catalog/divisiones/{id}/motivos", divisionId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<MotivoResponse>>() {
                    }));
            return motivos == null ? List.of() : motivos.stream()
                    .map(m -> new MotivoInfo(m.id(), m.codigo(), m.descripcion(), m.requiereLote()))
                    .toList();
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("CATALOGO_NO_DISPONIBLE", "catalog-service no respondió", e);
        }
    }

    record ProductoResponse(Long id, String sku, String descripcion, String unidadMedida, boolean admiteDecimales,
                            BigDecimal costoUnitario) {
    }

    record MotivoResponse(Long id, String codigo, String descripcion, boolean requiereLote) {
    }
}
