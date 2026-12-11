package com.openstore.replenishment.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import com.openstore.replenishment.domain.model.SolicitudReposicion;

@Entity
@Table(name = "reposicion_detalle")
public class ReposicionDetalleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudReposicionEntity solicitud;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "cantidad_sugerida", nullable = false,
            precision = 12, scale = 3)
    private BigDecimal cantidadSugerida;

    @Column(name = "cantidad_aprobada", precision = 12, scale = 3)
    private BigDecimal cantidadAprobada;

    @Column(name = "cantidad_recibida", precision = 12, scale = 3)
    private BigDecimal cantidadRecibida;

    protected ReposicionDetalleEntity() {
    }

    public ReposicionDetalleEntity(
            SolicitudReposicionEntity solicitud,
            SolicitudReposicion.Detalle detalle) {

        this.solicitud = solicitud;
        actualizar(detalle);
    }

    public void actualizar(SolicitudReposicion.Detalle detalle) {
        this.productoId = detalle.productoId();
        this.cantidadSugerida = detalle.cantidadSugerida();
        this.cantidadAprobada = detalle.cantidadAprobada();
        this.cantidadRecibida = detalle.cantidadRecibida();
    }

    public Long getId() {
        return id;
    }

    public Long getProductoId() {
        return productoId;
    }

    public BigDecimal getCantidadSugerida() {
        return cantidadSugerida;
    }

    public BigDecimal getCantidadAprobada() {
        return cantidadAprobada;
    }

    public BigDecimal getCantidadRecibida() {
        return cantidadRecibida;
    }
}