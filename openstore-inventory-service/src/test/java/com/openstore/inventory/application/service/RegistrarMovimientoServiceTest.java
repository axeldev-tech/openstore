package com.openstore.inventory.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase.Linea;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase.RegistrarMovimientoCommand;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase.ResultadoMovimiento;
import com.openstore.inventory.application.port.out.MovimientoRepositoryPort;
import com.openstore.inventory.application.port.out.StockRepositoryPort;
import com.openstore.inventory.domain.exception.TipoMovimientoInvalidoException;
import com.openstore.inventory.domain.model.MovimientoInventario;
import com.openstore.inventory.domain.model.Stock;
import com.openstore.inventory.domain.model.TipoMovimiento;

@ExtendWith(MockitoExtension.class)
class RegistrarMovimientoServiceTest {

    @Mock
    private StockRepositoryPort stocks;
    @Mock
    private MovimientoRepositoryPort movimientos;

    private RegistrarMovimientoService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-11T15:00:00Z"), ZoneId.of("America/Lima"));
        service = new RegistrarMovimientoService(stocks, movimientos, clock);
    }

    private static RegistrarMovimientoCommand merma(Linea... lineas) {
        return new RegistrarMovimientoCommand(1L, "merma", "MER-2026-000020", List.of(lineas));
    }

    @Test
    void descuentaElStockYGuardaElKardexConElSaldo() {
        when(movimientos.existe("MER-2026-000020", 4L)).thenReturn(false);
        when(stocks.buscarParaActualizar(1L, 4L))
                .thenReturn(Optional.of(Stock.reconstituir(10L, 1L, 4L, new BigDecimal("100"), 0)));

        ResultadoMovimiento resultado = service.registrar(merma(new Linea(4L, new BigDecimal("3"))));

        assertThat(resultado).isEqualTo(new ResultadoMovimiento(1, 0));
        ArgumentCaptor<Stock> stock = ArgumentCaptor.forClass(Stock.class);
        verify(stocks).guardar(stock.capture());
        assertThat(stock.getValue().getCantidad()).isEqualByComparingTo("97");
        ArgumentCaptor<MovimientoInventario> mov = ArgumentCaptor.forClass(MovimientoInventario.class);
        verify(movimientos).guardar(mov.capture());
        assertThat(mov.getValue().tipo()).isEqualTo(TipoMovimiento.MERMA);
        assertThat(mov.getValue().cantidad()).isEqualByComparingTo("-3");
        assertThat(mov.getValue().saldoResultante()).isEqualByComparingTo("97");
    }

    @Test
    void esIdempotenteUnaReferenciaYaAplicadaNoDescuentaOtraVez() {
        when(movimientos.existe("MER-2026-000020", 4L)).thenReturn(true);

        ResultadoMovimiento resultado = service.registrar(merma(new Linea(4L, new BigDecimal("3"))));

        assertThat(resultado).isEqualTo(new ResultadoMovimiento(0, 1));
        verify(stocks, never()).guardar(any());
        verify(movimientos, never()).guardar(any());
    }

    @Test
    void agrupaLineasDelMismoProductoEnUnSoloMovimiento() {
        when(movimientos.existe("MER-2026-000020", 4L)).thenReturn(false);
        when(stocks.buscarParaActualizar(1L, 4L)).thenReturn(Optional.empty());

        ResultadoMovimiento resultado = service.registrar(
                merma(new Linea(4L, new BigDecimal("2")), new Linea(4L, new BigDecimal("1"))));

        assertThat(resultado.aplicados()).isEqualTo(1);
        ArgumentCaptor<Stock> stock = ArgumentCaptor.forClass(Stock.class);
        verify(stocks).guardar(stock.capture());
        assertThat(stock.getValue().getCantidad()).isEqualByComparingTo("-3");
    }

    @Test
    void tipoDesconocidoEsUnErrorDeNegocio() {
        assertThatThrownBy(() -> service.registrar(
                new RegistrarMovimientoCommand(1L, "REGALO", "X", List.of(new Linea(4L, BigDecimal.ONE)))))
                .isInstanceOf(TipoMovimientoInvalidoException.class);
        assertThatThrownBy(() -> service.registrar(
                new RegistrarMovimientoCommand(1L, null, "X", List.of(new Linea(4L, BigDecimal.ONE)))))
                .isInstanceOf(TipoMovimientoInvalidoException.class);
    }
}
