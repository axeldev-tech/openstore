package com.openstore.inventory.domain.model;

import java.math.BigDecimal;

import com.openstore.inventory.domain.exception.CantidadMovimientoInvalidaException;

/**
 * Stock de un producto en una tienda.
 *
 * <p>Regla: una merma ya ocurrió físicamente, así que se descuenta aunque el saldo quede negativo.
 * Un saldo negativo indica que el sistema tenía menos de lo que había en tienda y se corrige con un ajuste (HU06).
 */
public class Stock {

    private final Long id;
    private final Long tiendaId;
    private final Long productoId;
    private BigDecimal cantidad;
    private final Integer version;

    private Stock(Long id, Long tiendaId, Long productoId, BigDecimal cantidad, Integer version) {
        this.id = id;
        this.tiendaId = tiendaId;
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.version = version;
    }

    /** Producto sin stock registrado en la tienda: empieza en cero. */
    public static Stock nuevo(Long tiendaId, Long productoId) {
        return new Stock(null, tiendaId, productoId, BigDecimal.ZERO, null);
    }

    public static Stock reconstituir(Long id, Long tiendaId, Long productoId, BigDecimal cantidad, Integer version) {
        return new Stock(id, tiendaId, productoId, cantidad, version);
    }

    /**
     * Aplica un movimiento y devuelve el saldo resultante.
     *
     * @param cantidad siempre positiva; el tipo decide si suma o resta
     */
    public BigDecimal aplicar(TipoMovimiento tipo, BigDecimal cantidad) {
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new CantidadMovimientoInvalidaException(productoId);
        }
        this.cantidad = tipo.signo() > 0 ? this.cantidad.add(cantidad) : this.cantidad.subtract(cantidad);
        return this.cantidad;
    }

    public Long getId() {
        return id;
    }

    public Long getTiendaId() {
        return tiendaId;
    }

    public Long getProductoId() {
        return productoId;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public Integer getVersion() {
        return version;
    }
}
