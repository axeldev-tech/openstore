package com.openstore.inventory.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "movimiento_inventario")
public class MovimientoInventarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private String referencia;

    @Column(nullable = false)
    private BigDecimal cantidad;

    @Column(name = "saldo_resultante", nullable = false)
    private BigDecimal saldoResultante;

    @Column(nullable = false)
    private LocalDateTime fecha;

    protected MovimientoInventarioEntity() {
    }

    public MovimientoInventarioEntity(Long tiendaId, Long productoId, String tipo, String referencia,
                                      BigDecimal cantidad, BigDecimal saldoResultante, LocalDateTime fecha) {
        this.tiendaId = tiendaId;
        this.productoId = productoId;
        this.tipo = tipo;
        this.referencia = referencia;
        this.cantidad = cantidad;
        this.saldoResultante = saldoResultante;
        this.fecha = fecha;
    }

    public Long getId() {
        return id;
    }

    public Long getProductoId() {
        return productoId;
    }

    public String getTipo() {
        return tipo;
    }

    public String getReferencia() {
        return referencia;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public BigDecimal getSaldoResultante() {
        return saldoResultante;
    }
}
