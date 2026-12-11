package com.openstore.replenishment.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class LimiteStockTest {

    @Test
    void crearConDatosValidos() {
        LimiteStock limite = new LimiteStock(
                1L, 10L, BigDecimal.ZERO, BigDecimal.TEN);

        assertEquals(1L, limite.tiendaId());
        assertEquals(10L, limite.productoId());
        assertEquals(BigDecimal.ZERO, limite.minimo());
        assertEquals(BigDecimal.TEN, limite.maximo());
    }

    @Test
    void crearConMinimoIgualMaximo() {
        LimiteStock limite = new LimiteStock(
                1L, 10L, BigDecimal.TEN, BigDecimal.TEN);

        assertNotNull(limite);
    }

    @Test
    void crearConMinimoNegativo() {
        assertThrows(IllegalArgumentException.class, () ->
                new LimiteStock(
                        1L, 10L, BigDecimal.valueOf(-1), BigDecimal.TEN));
    }

    @Test
    void crearConMaximoNegativo() {
        assertThrows(IllegalArgumentException.class, () ->
                new LimiteStock(
                        1L, 10L, BigDecimal.ZERO, BigDecimal.valueOf(-1)));
    }

    @Test
    void crearConMaximoMenorQueMinimo() {
        assertThrows(IllegalArgumentException.class, () ->
                new LimiteStock(
                        1L, 10L, BigDecimal.TEN, BigDecimal.ONE));
    }

    @Test
    void crearConMinimoNulo() {
        assertThrows(IllegalArgumentException.class, () ->
                new LimiteStock(1L, 10L, null, BigDecimal.TEN));
    }

    @Test
    void crearConMaximoNulo() {
        assertThrows(IllegalArgumentException.class, () ->
                new LimiteStock(1L, 10L, BigDecimal.ZERO, null));
    }

    @Test
    void crearConTiendaNula() {
        assertThrows(NullPointerException.class, () ->
                new LimiteStock(
                        null, 10L, BigDecimal.ZERO, BigDecimal.TEN));
    }

    @Test
    void crearConProductoNulo() {
        assertThrows(NullPointerException.class, () ->
                new LimiteStock(
                        1L, null, BigDecimal.ZERO, BigDecimal.TEN));
    }
}
