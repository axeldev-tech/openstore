package com.openstore.waste.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.waste.application.port.in.AprobarMermaUseCase;
import com.openstore.waste.application.port.in.ConsultarMermasUseCase;
import com.openstore.waste.application.port.in.ConsultarMermasUseCase.MermaResumen;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.LineaCommand;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.MermaRegistrada;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.RegistrarMermaCommand;
import com.openstore.waste.application.port.in.ValidarMermaUseCase;
import com.openstore.waste.application.port.out.CatalogoPort;
import com.openstore.waste.application.port.out.CatalogoPort.MotivoInfo;
import com.openstore.waste.application.port.out.CatalogoPort.ProductoInfo;
import com.openstore.waste.application.port.out.InventarioPort;
import com.openstore.waste.application.port.out.InventarioPort.LineaDescuento;
import com.openstore.waste.infrastructure.adapter.out.persistence.MermaHistorialEntity;
import com.openstore.waste.infrastructure.adapter.out.persistence.MermaHistorialJpaRepository;
import com.openstore.waste.infrastructure.adapter.out.persistence.MermaJpaRepository;

/**
 * HU04 + HU05 de punta a punta contra PostgreSQL real: registrar → validar → aprobar,
 * con historial y columnas de auditoría. catalog e inventory se simulan con @MockitoBean. Requiere Docker.
 */
@SpringBootTest
@Testcontainers
class FlujoAprobacionMermaIT {

    private static final Long TIENDA = 1L;
    private static final Long OPERADOR = 7L;
    private static final Long SUPERVISOR = 8L;
    private static final Long JEFE = 9L;

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @MockitoBean
    private CatalogoPort catalogo;
    @MockitoBean
    private InventarioPort inventario;

    @Autowired
    private RegistrarMermaUseCase registrarMerma;
    @Autowired
    private ValidarMermaUseCase validarMerma;
    @Autowired
    private AprobarMermaUseCase aprobarMerma;
    @Autowired
    private ConsultarMermasUseCase consultarMermas;
    @Autowired
    private MermaJpaRepository mermaRepository;
    @Autowired
    private MermaHistorialJpaRepository historialRepository;

    @BeforeEach
    void catalogo() {
        when(catalogo.motivosDeDivision(3L)).thenReturn(List.of(new MotivoInfo(3L, "EMPAQUE", "Empaque roto", false)));
        when(catalogo.buscarProducto("7750000000042", null))
                .thenReturn(new ProductoInfo(4L, "300001", "Yogur fresa 1 L", "UND", false, new BigDecimal("6.9000")));
    }

    private MermaRegistrada registrar() {
        return registrarMerma.registrar(new RegistrarMermaCommand(TIENDA, 3L, OPERADOR, List.of(
                new LineaCommand("7750000000042", null, 3L, new BigDecimal("2"), null, null),
                new LineaCommand("7750000000042", null, 3L, new BigDecimal("1"), null, null))));
    }

    @Test
    void registrarValidarYAprobarDescuentaStockYDejaTresEventosEnElHistorial() {
        MermaRegistrada registrada = registrar();

        assertThat(consultarMermas.listar(TIENDA, "REGISTRADA")).extracting(MermaResumen::id).contains(registrada.id());

        validarMerma.validar(registrada.id(), SUPERVISOR, TIENDA, "Conforme");
        aprobarMerma.aprobar(registrada.id(), JEFE, TIENDA);

        verify(inventario).descontarStock(eq(TIENDA), eq(registrada.codigo()),
                eq(List.of(new LineaDescuento(4L, new BigDecimal("3.000")))));
        assertThat(mermaRepository.findById(registrada.id())).hasValueSatisfying(m -> {
            assertThat(m.getEstado()).isEqualTo("APROBADA");
            assertThat(m.getValidadoPor()).isEqualTo(SUPERVISOR);
            assertThat(m.getAprobadoPor()).isEqualTo(JEFE);
            assertThat(m.getFechaValidacion()).isNotNull();
            assertThat(m.getFechaAprobacion()).isNotNull();
            assertThat(m.getVersion()).isEqualTo(2);
        });
        assertThat(historialRepository.findByMermaIdOrderByFechaAscIdAsc(registrada.id()))
                .extracting(MermaHistorialEntity::getEstadoNuevo)
                .containsExactly("REGISTRADA", "VALIDADA", "APROBADA");
        assertThat(consultarMermas.detalle(registrada.id(), TIENDA).lineas()).hasSize(2);
    }

    @Test
    void siInventarioFallaLaMermaSigueValidadaYSinEventoDeAprobacion() {
        MermaRegistrada registrada = registrar();
        validarMerma.validar(registrada.id(), SUPERVISOR, TIENDA, null);
        doThrow(new DependencyUnavailableException("INVENTARIO_NO_DISPONIBLE", "caído", null))
                .when(inventario).descontarStock(anyLong(), anyString(), anyList());

        assertThatThrownBy(() -> aprobarMerma.aprobar(registrada.id(), JEFE, TIENDA))
                .isInstanceOf(DependencyUnavailableException.class);

        assertThat(mermaRepository.findById(registrada.id()))
                .hasValueSatisfying(m -> assertThat(m.getEstado()).isEqualTo("VALIDADA"));
        assertThat(historialRepository.findByMermaIdOrderByFechaAscIdAsc(registrada.id())).hasSize(2);
    }

    @Test
    void rechazarGuardaElMotivo() {
        MermaRegistrada registrada = registrar();

        validarMerma.rechazar(registrada.id(), SUPERVISOR, TIENDA, "Producto en buen estado");

        assertThat(mermaRepository.findById(registrada.id())).hasValueSatisfying(m -> {
            assertThat(m.getEstado()).isEqualTo("RECHAZADA");
            assertThat(m.getMotivoRechazo()).isEqualTo("Producto en buen estado");
        });
    }
}
