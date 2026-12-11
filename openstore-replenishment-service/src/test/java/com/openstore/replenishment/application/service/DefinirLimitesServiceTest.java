package com.openstore.replenishment.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.replenishment.application.port.out.LimiteStockRepositoryPort;
import com.openstore.replenishment.domain.model.LimiteStock;

@ExtendWith(MockitoExtension.class)
class DefinirLimitesServiceTest {

    @Mock
    private LimiteStockRepositoryPort repository;

    private DefinirLimitesService service;

    @BeforeEach
    void setUp() {
        service = new DefinirLimitesService(repository);
    }

    @Test
    void defineLimitesValidos() {

        service.definir(
                1L,
                10L,
                BigDecimal.ZERO,
                BigDecimal.TEN
        );

        ArgumentCaptor<LimiteStock> captor =
                ArgumentCaptor.forClass(LimiteStock.class);

        verify(repository).upsert(captor.capture());

        LimiteStock limite = captor.getValue();

        assertThat(limite.tiendaId()).isEqualTo(1L);
        assertThat(limite.productoId()).isEqualTo(10L);
        assertThat(limite.minimo()).isEqualByComparingTo("0");
        assertThat(limite.maximo()).isEqualByComparingTo("10");
    }

    @Test
    void permiteMinimoIgualAlMaximo() {

        service.definir(
                1L,
                10L,
                BigDecimal.TEN,
                BigDecimal.TEN
        );

        verify(repository).upsert(
                org.mockito.ArgumentMatchers.any(LimiteStock.class)
        );
    }

    @Test
    void rechazaMinimoNegativo() {

        assertThatThrownBy(() ->
                service.definir(
                        1L, 10L,
                        BigDecimal.valueOf(-1),
                        BigDecimal.TEN
                ))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void rechazaMaximoNegativo() {

        assertThatThrownBy(() ->
                service.definir(
                        1L, 10L,
                        BigDecimal.ZERO,
                        BigDecimal.valueOf(-1)
                ))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void rechazaMaximoMenorAlMinimo() {

        assertThatThrownBy(() ->
                service.definir(
                        1L, 10L,
                        BigDecimal.TEN,
                        BigDecimal.ONE
                ))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void rechazaMinimoNulo() {

        assertThatThrownBy(() ->
                service.definir(
                        1L, 10L,
                        null,
                        BigDecimal.TEN
                ))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void rechazaMaximoNulo() {

        assertThatThrownBy(() ->
                service.definir(
                        1L, 10L,
                        BigDecimal.ZERO,
                        null
                ))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void rechazaTiendaNula() {

        assertThatThrownBy(() ->
                service.definir(
                        null, 10L,
                        BigDecimal.ZERO,
                        BigDecimal.TEN
                ))
                .isInstanceOf(NullPointerException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void rechazaProductoNulo() {

        assertThatThrownBy(() ->
                service.definir(
                        1L, null,
                        BigDecimal.ZERO,
                        BigDecimal.TEN
                ))
                .isInstanceOf(NullPointerException.class);

        verifyNoInteractions(repository);
    }
}