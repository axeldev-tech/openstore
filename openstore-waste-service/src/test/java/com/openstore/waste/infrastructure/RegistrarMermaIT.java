package com.openstore.waste.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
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

import com.openstore.waste.application.port.in.RegistrarMermaUseCase;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.LineaCommand;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.MermaRegistrada;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.RegistrarMermaCommand;
import com.openstore.waste.application.port.out.CatalogoPort;
import com.openstore.waste.application.port.out.CatalogoPort.MotivoInfo;
import com.openstore.waste.application.port.out.CatalogoPort.ProductoInfo;
import com.openstore.waste.infrastructure.adapter.out.persistence.MermaHistorialJpaRepository;
import com.openstore.waste.infrastructure.adapter.out.persistence.MermaJpaRepository;

/**
 * Prueba de integración: PostgreSQL real (Testcontainers) + migraciones Flyway + JPA.
 * catalog-service se simula con @MockitoBean. Requiere Docker. Se ejecuta con: mvn verify
 */
@SpringBootTest
@Testcontainers
class RegistrarMermaIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @MockitoBean
    private CatalogoPort catalogo;

    @Autowired
    private RegistrarMermaUseCase registrarMerma;
    @Autowired
    private MermaJpaRepository mermaRepository;
    @Autowired
    private MermaHistorialJpaRepository historialRepository;

    @Test
    void guardaCabeceraDetallesEHistorial() {
        when(catalogo.motivosDeDivision(3L)).thenReturn(List.of(new MotivoInfo(3L, "EMPAQUE", "Empaque roto", false)));
        when(catalogo.buscarProducto("7750000000042", null))
                .thenReturn(new ProductoInfo(4L, "300001", "Yogur fresa 1 L", "UND", false, new BigDecimal("6.9000")));

        MermaRegistrada registrada = registrarMerma.registrar(new RegistrarMermaCommand(1L, 3L, 7L, List.of(
                new LineaCommand("7750000000042", null, 3L, new BigDecimal("2"), null, null),
                new LineaCommand("7750000000042", null, 3L, new BigDecimal("1"), null, "Segunda caja"))));

        assertThat(registrada.codigo()).matches("MER-\\d{4}-\\d{6}");
        assertThat(mermaRepository.findById(registrada.id())).hasValueSatisfying(m -> {
            assertThat(m.getEstado()).isEqualTo("REGISTRADA");
            assertThat(m.getCostoTotal()).isEqualByComparingTo("20.7000");
        });
        assertThat(historialRepository.findByMermaIdOrderByFechaAscIdAsc(registrada.id()))
                .singleElement()
                .satisfies(h -> assertThat(h.getEstadoNuevo()).isEqualTo("REGISTRADA"));
    }
}
