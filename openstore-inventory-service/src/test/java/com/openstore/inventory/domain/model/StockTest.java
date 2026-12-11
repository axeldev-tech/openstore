package com.openstore.inventory.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.openstore.inventory.domain.exception.CantidadMovimientoInvalidaException;

class StockTest {

    @Test
    void unaMermaRestaYDevuelveElSaldo() {
        Stock stock = Stock.reconstituir(1L, 1L, 4L, new BigDecimal("100.000"), 0);

        BigDecimal saldo = stock.aplicar(TipoMovimiento.MERMA, new BigDecimal("3"));

        assertThat(saldo).isEqualByComparingTo("97");
        assertThat(stock.getCantidad()).isEqualByComparingTo("97");
    }

    @Test
    void unaEntradaSuma() {
        Stock stock = Stock.reconstituir(1L, 1L, 4L, new BigDecimal("10"), 0);

        assertThat(stock.aplicar(TipoMovimiento.AJUSTE_ENTRADA, new BigDecimal("2.5"))).isEqualByComparingTo("12.5");
    }

    @Test
    void laMermaSeDescuentaAunqueElSaldoQuedeNegativo() {
        Stock stock = Stock.nuevo(1L, 9L);

        assertThat(stock.aplicar(TipoMovimiento.MERMA, new BigDecimal("2"))).isEqualByComparingTo("-2");
        assertThat(stock.getId()).isNull();
        assertThat(stock.getTiendaId()).isEqualTo(1L);
        assertThat(stock.getProductoId()).isEqualTo(9L);
        assertThat(stock.getVersion()).isNull();
    }

    @Test
    void laCantidadDebeSerPositiva() {
        Stock stock = Stock.nuevo(1L, 9L);

        assertThatThrownBy(() -> stock.aplicar(TipoMovimiento.MERMA, BigDecimal.ZERO))
                .isInstanceOf(CantidadMovimientoInvalidaException.class);
        assertThatThrownBy(() -> stock.aplicar(TipoMovimiento.MERMA, null))
                .isInstanceOf(CantidadMovimientoInvalidaException.class);
    }

    @Test
    void elMovimientoGuardaLaCantidadConSignoYElSaldo() {
        Stock stock = Stock.reconstituir(1L, 1L, 4L, new BigDecimal("100"), 0);
        stock.aplicar(TipoMovimiento.MERMA, new BigDecimal("3"));
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 11, 10, 0);

        MovimientoInventario salida = MovimientoInventario.de(stock, TipoMovimiento.MERMA, "MER-1", new BigDecimal("3"), ahora);
        MovimientoInventario entrada =
                MovimientoInventario.de(stock, TipoMovimiento.AJUSTE_ENTRADA, "AJ-1", new BigDecimal("1"), ahora);

        assertThat(salida.cantidad()).isEqualByComparingTo("-3");
        assertThat(salida.saldoResultante()).isEqualByComparingTo("97");
        assertThat(entrada.cantidad()).isEqualByComparingTo("1");
    }
}
