
package com.openstore.replenishment.infrastructure.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class LimiteStockEntityTest {

    @Test
    void constructor_asignaLosValoresCorrectamente() {

        LimiteStockEntity entity = new LimiteStockEntity(
                1L,
                10L,
                new BigDecimal("5.000"),
                new BigDecimal("50.000")
        );

        assertThat(entity.getTiendaId()).isEqualTo(1L);
        assertThat(entity.getProductoId()).isEqualTo(10L);
        assertThat(entity.getStockMinimo())
                .isEqualByComparingTo("5.000");
        assertThat(entity.getStockMaximo())
                .isEqualByComparingTo("50.000");
    }

    @Test
    void getId_sinPersistirDevuelveNulo() {

        LimiteStockEntity entity = new LimiteStockEntity(
                1L,
                10L,
                BigDecimal.TEN,
                BigDecimal.valueOf(100)
        );

        assertThat(entity.getId()).isNull();
    }
}
