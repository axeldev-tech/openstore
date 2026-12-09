package com.openstore.waste.infrastructure.adapter.out.persistence;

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

@Entity
@Table(name = "merma_detalle")
public class MermaDetalleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merma_id")
    private MermaEntity merma;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private String descripcion;

    @Column(name = "motivo_id", nullable = false)
    private Long motivoId;

    @Column(nullable = false)
    private BigDecimal cantidad;

    @Column(name = "unidad_medida", nullable = false)
    private String unidadMedida;

    @Column(name = "costo_unitario", nullable = false)
    private BigDecimal costoUnitario;

    private String lote;

    private String observacion;

    protected MermaDetalleEntity() {
    }

    public MermaDetalleEntity(Long productoId, String sku, String descripcion, Long motivoId, BigDecimal cantidad,
                              String unidadMedida, BigDecimal costoUnitario, String lote, String observacion) {
        this.productoId = productoId;
        this.sku = sku;
        this.descripcion = descripcion;
        this.motivoId = motivoId;
        this.cantidad = cantidad;
        this.unidadMedida = unidadMedida;
        this.costoUnitario = costoUnitario;
        this.lote = lote;
        this.observacion = observacion;
    }

    void asignarMerma(MermaEntity merma) {
        this.merma = merma;
    }

    public Long getProductoId() {
        return productoId;
    }

    public String getSku() {
        return sku;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Long getMotivoId() {
        return motivoId;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public BigDecimal getCostoUnitario() {
        return costoUnitario;
    }

    public String getLote() {
        return lote;
    }

    public String getObservacion() {
        return observacion;
    }
}
