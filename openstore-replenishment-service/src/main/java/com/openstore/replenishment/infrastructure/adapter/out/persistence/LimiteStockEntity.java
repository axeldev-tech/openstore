package com.openstore.replenishment.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad JPA para la tabla limite_stock.
 */
@Entity
@Table(name = "limite_stock")
public class LimiteStockEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "stock_minimo", nullable = false, precision = 12, scale = 3)
    private BigDecimal stockMinimo;

    @Column(name = "stock_maximo", nullable = false, precision = 12, scale = 3)
    private BigDecimal stockMaximo;

    protected LimiteStockEntity() {
    }

    public LimiteStockEntity(Long tiendaId, Long productoId,
                             BigDecimal stockMinimo, BigDecimal stockMaximo) {
        this.tiendaId = tiendaId;
        this.productoId = productoId;
        this.stockMinimo = stockMinimo;
        this.stockMaximo = stockMaximo;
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

    public BigDecimal getStockMinimo() {
        return stockMinimo;
    }

    public BigDecimal getStockMaximo() {
        return stockMaximo;
    }
}