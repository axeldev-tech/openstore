package com.openstore.replenishment.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.openstore.replenishment.application.port.in.DefinirLimitesUseCase;
import com.openstore.replenishment.infrastructure.adapter.out.persistence.LimiteStockJpaRepository;

/**
 * Pruebas de integración de HU07 con PostgreSQL y Flyway.
 */
@SpringBootTest
@Testcontainers
class LimiteStockIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private DefinirLimitesUseCase definirLimitesUseCase;

    @Autowired
    private LimiteStockJpaRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void limpiar() {
        repository.deleteAll();
    }

    @Test
    void registraLimitesEnBaseDeDatos() {

        definirLimitesUseCase.definir(
                1L,
                15L,
                new BigDecimal("10"),
                new BigDecimal("100")
        );

        assertThat(repository.findAll())
                .singleElement()
                .satisfies(limite -> {
                    assertThat(limite.getTiendaId()).isEqualTo(1L);
                    assertThat(limite.getProductoId()).isEqualTo(15L);
                    assertThat(limite.getStockMinimo())
                            .isEqualByComparingTo("10");
                    assertThat(limite.getStockMaximo())
                            .isEqualByComparingTo("100");
                });
    }

    @Test
    void actualizaLimitesExistentes() {

        definirLimitesUseCase.definir(
                1L, 15L,
                new BigDecimal("10"),
                new BigDecimal("100")
        );

        definirLimitesUseCase.definir(
                1L, 15L,
                new BigDecimal("20"),
                new BigDecimal("150")
        );

        assertThat(repository.count()).isEqualTo(1);

        assertThat(repository.findAll())
                .singleElement()
                .satisfies(limite -> {
                    assertThat(limite.getStockMinimo())
                            .isEqualByComparingTo("20");
                    assertThat(limite.getStockMaximo())
                            .isEqualByComparingTo("150");
                });
    }

    @Test
    void permiteMismoProductoEnTiendasDiferentes() {

        definirLimitesUseCase.definir(
                1L, 15L,
                new BigDecimal("10"),
                new BigDecimal("100")
        );

        definirLimitesUseCase.definir(
                2L, 15L,
                new BigDecimal("20"),
                new BigDecimal("200")
        );

        assertThat(repository.count()).isEqualTo(2);
    }

    @Test
    void baseDatosRechazaMinimoNegativo() {

        assertThatThrownBy(() ->
                jdbcTemplate.update("""
                    INSERT INTO limite_stock
                    (tienda_id, producto_id, stock_minimo, stock_maximo)
                    VALUES (1, 20, -5, 100)
                    """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void baseDatosRechazaMaximoNegativo() {

        assertThatThrownBy(() ->
                jdbcTemplate.update("""
                    INSERT INTO limite_stock
                    (tienda_id, producto_id, stock_minimo, stock_maximo)
                    VALUES (1, 21, 0, -10)
                    """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void baseDatosRechazaMaximoMenorAlMinimo() {

        assertThatThrownBy(() ->
                jdbcTemplate.update("""
                    INSERT INTO limite_stock
                    (tienda_id, producto_id, stock_minimo, stock_maximo)
                    VALUES (1, 22, 100, 50)
                    """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}