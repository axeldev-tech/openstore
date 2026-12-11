package com.openstore.inventory.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.inventory.application.port.in.ConsultarStockUseCase.StockActual;
import com.openstore.inventory.application.port.out.StockRepositoryPort;
import com.openstore.inventory.domain.model.Stock;

@ExtendWith(MockitoExtension.class)
class ConsultarStockServiceTest {

    @Mock
    private StockRepositoryPort stocks;

    @Test
    void devuelveElStockDeLosProductosPedidos() {
        when(stocks.buscar(1L, List.of(4L))).thenReturn(List.of(Stock.reconstituir(1L, 1L, 4L, new BigDecimal("97"), 1)));

        List<StockActual> resultado = new ConsultarStockService(stocks).consultar(1L, List.of(4L));

        assertThat(resultado).containsExactly(new StockActual(4L, new BigDecimal("97")));
    }

    @Test
    void sinFiltroConsultaTodoElStockDeLaTienda() {
        when(stocks.buscar(1L, List.of())).thenReturn(List.of());

        assertThat(new ConsultarStockService(stocks).consultar(1L, null)).isEmpty();
    }
}
