package com.openstore.waste.infrastructure.adapter.out.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.openstore.commons.error.BusinessRuleException;
import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.commons.web.RestClientFactory;
import com.openstore.waste.application.port.out.InventarioPort.LineaDescuento;
import com.sun.net.httpserver.HttpServer;

/** Prueba el adaptador contra un servidor HTTP real y liviano (el que trae el JDK), sin Spring. */
class InventarioRestAdapterTest {

    private HttpServer server;

    @AfterEach
    void detener() {
        if (server != null) {
            server.stop(0);
        }
    }

    private InventarioRestAdapter adaptadorQueResponde(int status, AtomicReference<String> cuerpoRecibido,
                                                       AtomicInteger llamadas) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/api/inventory/stock/movimientos", exchange -> {
            llamadas.incrementAndGet();
            cuerpoRecibido.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] respuesta = "{}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, respuesta.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(respuesta);
            }
        });
        server.start();
        String url = "http://localhost:" + server.getAddress().getPort();
        return new InventarioRestAdapter(RestClientFactory.create(url, Duration.ofSeconds(1), Duration.ofSeconds(1)));
    }

    @Test
    void enviaUnMovimientoTipoMermaConLaReferenciaYLasLineas() throws IOException {
        AtomicReference<String> cuerpo = new AtomicReference<>();
        AtomicInteger llamadas = new AtomicInteger();
        InventarioRestAdapter adaptador = adaptadorQueResponde(200, cuerpo, llamadas);

        adaptador.descontarStock(1L, "MER-2026-000020", List.of(new LineaDescuento(4L, new BigDecimal("3"))));

        assertThat(llamadas).hasValue(1);
        assertThat(cuerpo.get())
                .contains("\"tiendaId\":1")
                .contains("\"tipo\":\"MERMA\"")
                .contains("\"referencia\":\"MER-2026-000020\"")
                .contains("\"productoId\":4")
                .contains("\"cantidad\":3");
    }

    @Test
    void unRechazo4xxEsUnErrorDeNegocioYNoSeReintenta() throws IOException {
        AtomicInteger llamadas = new AtomicInteger();
        InventarioRestAdapter adaptador = adaptadorQueResponde(403, new AtomicReference<>(), llamadas);

        assertThatThrownBy(() -> adaptador.descontarStock(1L, "MER-1", List.of()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("403");
        assertThat(llamadas).hasValue(1);
    }

    @Test
    void unError5xxSeTraduceA503() throws IOException {
        InventarioRestAdapter adaptador = adaptadorQueResponde(500, new AtomicReference<>(), new AtomicInteger());

        assertThatThrownBy(() -> adaptador.descontarStock(1L, "MER-1", List.of()))
                .isInstanceOf(DependencyUnavailableException.class);
    }

    @Test
    void siInventarioEstaCaidoReintentaUnaVezYDevuelve503() {
        // Puerto sin servidor escuchando: conexión rechazada
        InventarioRestAdapter adaptador = new InventarioRestAdapter(
                RestClientFactory.create("http://localhost:1", Duration.ofMillis(300), Duration.ofMillis(300)));

        assertThatThrownBy(() -> adaptador.descontarStock(1L, "MER-1", List.of()))
                .isInstanceOf(DependencyUnavailableException.class)
                .hasMessageContaining("sigue VALIDADA");
    }
}
