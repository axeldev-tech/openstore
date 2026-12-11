package com.openstore.inventory.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.openstore.inventory.application.port.in.ConsultarStockUseCase;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase.Linea;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase.RegistrarMovimientoCommand;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase.ResultadoMovimiento;
import com.openstore.inventory.infrastructure.adapter.out.persistence.MovimientoInventarioJpaRepository;

/** HU05 (lado inventario) contra PostgreSQL real: descuento, kardex e idempotencia. Requiere Docker. */
@SpringBootTest
@Testcontainers
class MovimientoStockIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private RegistrarMovimientoUseCase registrarMovimiento;
    @Autowired
    private ConsultarStockUseCase consultarStock;
    @Autowired
    private MovimientoInventarioJpaRepository movimientos;

    @Test
    void descuentaUnaSolaVezAunqueLaMismaReferenciaLlegueDosVeces() {
        RegistrarMovimientoCommand merma = new RegistrarMovimientoCommand(1L, "MERMA", "MER-2026-000777",
                List.of(new Linea(4L, new BigDecimal("2")), new Linea(4L, new BigDecimal("1")),
                        new Linea(5L, new BigDecimal("4"))));

        ResultadoMovimiento primera = registrarMovimiento.registrar(merma);
        ResultadoMovimiento segunda = registrarMovimiento.registrar(merma);

        assertThat(primera).isEqualTo(new ResultadoMovimiento(2, 0));
        assertThat(segunda).isEqualTo(new ResultadoMovimiento(0, 2));
        assertThat(consultarStock.consultar(1L, List.of(4L, 5L)))
                .extracting(s -> s.cantidad().stripTrailingZeros().toPlainString())
                .containsExactly("97", "96");
        assertThat(movimientos.findByReferenciaOrderById("MER-2026-000777"))
                .hasSize(2)
                .allSatisfy(m -> assertThat(m.getTipo()).isEqualTo("MERMA"));
    }

    @Test
    void unProductoSinStockQuedaEnNegativo() {
        registrarMovimiento.registrar(new RegistrarMovimientoCommand(2L, "MERMA", "MER-2026-000888",
                List.of(new Linea(99L, new BigDecimal("2")))));

        assertThat(consultarStock.consultar(2L, List.of(99L)))
                .singleElement()
                .satisfies(s -> assertThat(s.cantidad()).isEqualByComparingTo("-2"));
    }

    @Test
    void elStockInicialTieneLosCincoProductosPorTienda() {
        assertThat(consultarStock.consultar(2L, List.of(1L, 2L, 3L, 4L, 5L))).hasSize(5);
    }
}
