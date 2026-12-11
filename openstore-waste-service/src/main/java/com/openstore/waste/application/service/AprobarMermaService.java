package com.openstore.waste.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.waste.application.port.in.AprobarMermaUseCase;
import com.openstore.waste.application.port.out.InventarioPort;
import com.openstore.waste.application.port.out.InventarioPort.LineaDescuento;
import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;
import com.openstore.waste.domain.model.LineaMerma;
import com.openstore.waste.domain.model.Merma;

/**
 * Caso de uso HU05. Orden de los pasos (CA3, sin cambios parciales):
 * 1) el dominio verifica que la merma esté VALIDADA, antes de llamar a otro servicio;
 * 2) se descuenta el stock en inventory-service; si falla, la excepción revierte la transacción
 *    y la merma sigue VALIDADA;
 * 3) solo entonces se guarda el nuevo estado y el historial.
 * Si el paso 3 fallara después del 2, reintentar es seguro: inventory no descuenta dos veces la misma referencia.
 */
@Service
public class AprobarMermaService implements AprobarMermaUseCase {

    private final MermaRepositoryPort mermas;
    private final InventarioPort inventario;
    private final Clock clock;

    public AprobarMermaService(MermaRepositoryPort mermas, InventarioPort inventario, Clock clock) {
        this.mermas = mermas;
        this.inventario = inventario;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void aprobar(Long mermaId, Long usuarioId, Long tiendaId) {
        Merma merma = obtenerDeTienda(mermaId, tiendaId);
        merma.aprobar(usuarioId, LocalDateTime.now(clock));
        inventario.descontarStock(tiendaId, merma.getCodigo(), agruparPorProducto(merma.getLineas()));
        mermas.guardar(merma);
    }

    @Override
    @Transactional
    public void rechazar(Long mermaId, Long usuarioId, Long tiendaId, String motivo) {
        Merma merma = obtenerDeTienda(mermaId, tiendaId);
        merma.rechazarEnAprobacion(usuarioId, motivo, LocalDateTime.now(clock));
        mermas.guardar(merma);
    }

    /**
     * Una merma puede tener el mismo producto en varias líneas (por ejemplo, con motivos distintos).
     * inventory recibe un solo movimiento por producto, porque la idempotencia es por (referencia, producto).
     */
    static List<LineaDescuento> agruparPorProducto(List<LineaMerma> lineas) {
        Map<Long, BigDecimal> totales = new LinkedHashMap<>();
        lineas.forEach(l -> totales.merge(l.productoId(), l.cantidad(), BigDecimal::add));
        return totales.entrySet().stream()
                .map(e -> new LineaDescuento(e.getKey(), e.getValue()))
                .toList();
    }

    private Merma obtenerDeTienda(Long mermaId, Long tiendaId) {
        return mermas.buscarPorId(mermaId)
                .filter(m -> m.perteneceA(tiendaId))
                .orElseThrow(() -> new MermaNoEncontradaException(mermaId));
    }
}
