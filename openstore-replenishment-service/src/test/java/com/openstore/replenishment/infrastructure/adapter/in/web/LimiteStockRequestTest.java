
package com.openstore.replenishment.infrastructure.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class LimiteStockRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void aceptaLimitesValidos() {
        LimiteStockRequest request = new LimiteStockRequest(
                15L, new BigDecimal("10"), new BigDecimal("100"));

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void aceptaMinimoIgualMaximo() {
        LimiteStockRequest request = new LimiteStockRequest(
                15L, new BigDecimal("50"), new BigDecimal("50"));

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void rechazaProductoNulo() {
        LimiteStockRequest request = new LimiteStockRequest(
                null, BigDecimal.TEN, BigDecimal.TEN);

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaMinimoNulo() {
        LimiteStockRequest request = new LimiteStockRequest(
                15L, null, BigDecimal.TEN);

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaMaximoNulo() {
        LimiteStockRequest request = new LimiteStockRequest(
                15L, BigDecimal.TEN, null);

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaMinimoNegativo() {
        LimiteStockRequest request = new LimiteStockRequest(
                15L, BigDecimal.valueOf(-1), BigDecimal.TEN);

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaMaximoNegativo() {
        LimiteStockRequest request = new LimiteStockRequest(
                15L, BigDecimal.ZERO, BigDecimal.valueOf(-1));

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void rechazaMaximoMenorAlMinimo() {
        LimiteStockRequest request = new LimiteStockRequest(
                15L, new BigDecimal("100"), new BigDecimal("50"));

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
