package com.openstore.waste.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.openstore.waste.application.port.in.ConsultarHistorialMermaUseCase;
import com.openstore.waste.application.port.in.ConsultarHistorialMermaUseCase.EventoHistorial;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.LineaCommand;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.MermaRegistrada;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.RegistrarMermaCommand;
import com.openstore.waste.application.port.out.CatalogoPort;
import com.openstore.waste.application.port.out.CatalogoPort.MotivoInfo;
import com.openstore.waste.application.port.out.CatalogoPort.ProductoInfo;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;

/**
 * Prueba de integración de HU11: PostgreSQL real (Testcontainers) + Flyway + JPA.
 * catalog-service se simula con @MockitoBean. Requiere Docker. Se ejecuta con: mvn verify
 */
@SpringBootTest
@Testcontainers
class HistorialMermaIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @MockitoBean
    private CatalogoPort catalogo;

    @Autowired
    private RegistrarMermaUseCase registrarMerma;
    @Autowired
    private ConsultarHistorialMermaUseCase consultarHistorial;

    private MermaRegistrada registrarMermaEnTienda1() {
        when(catalogo.motivosDeDivision(3L)).thenReturn(List.of(new MotivoInfo(3L, "EMPAQUE", "Empaque roto", false)));
        when(catalogo.buscarProducto("7750000000042", null))
                .thenReturn(new ProductoInfo(4L, "300001", "Yogur fresa 1 L", "UND", false, new BigDecimal("6.9000")));
        return registrarMerma.registrar(new RegistrarMermaCommand(1L, 3L, 7L, List.of(
                new LineaCommand("7750000000042", null, 3L, new BigDecimal("2"), null, null))));
    }

    @Test
    void unaMermaRecienRegistradaTieneUnSoloEventoSinEstadoAnterior() {
        MermaRegistrada registrada = registrarMermaEnTienda1();

        List<EventoHistorial> eventos = consultarHistorial.consultar(registrada.id(), 1L);

        assertThat(eventos).singleElement().satisfies(e -> {
            assertThat(e.estadoAnterior()).isNull();
            assertThat(e.estadoNuevo()).isEqualTo("REGISTRADA");
            assertThat(e.usuarioId()).isEqualTo(7L);
            assertThat(e.fecha()).isNotNull();
        });
    }

    @Test
    void otraTiendaNoPuedeVerElHistorial() {
        MermaRegistrada registrada = registrarMermaEnTienda1();

        assertThatThrownBy(() -> consultarHistorial.consultar(registrada.id(), 2L))
                .isInstanceOf(MermaNoEncontradaException.class);
    }
}
