package com.openstore.waste.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Entidad JPA: vive solo en infraestructura. El dominio usa Merma, no esta clase. */
@Entity
@Table(name = "merma")
public class MermaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Column(name = "division_id", nullable = false)
    private Long divisionId;

    @Column(nullable = false)
    private String estado;

    @Column(name = "costo_total", nullable = false)
    private BigDecimal costoTotal;

    @Column(name = "registrado_por", nullable = false)
    private Long registradoPor;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "validado_por")
    private Long validadoPor;

    @Column(name = "fecha_validacion")
    private LocalDateTime fechaValidacion;

    @Column(name = "aprobado_por")
    private Long aprobadoPor;

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @Column(name = "motivo_rechazo")
    private String motivoRechazo;

    @Version
    private Integer version;

    @OneToMany(mappedBy = "merma", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MermaDetalleEntity> detalles = new ArrayList<>();

    protected MermaEntity() {
    }

    public MermaEntity(String codigo, Long tiendaId, Long divisionId, String estado, BigDecimal costoTotal,
                       Long registradoPor, LocalDateTime fechaRegistro) {
        this.codigo = codigo;
        this.tiendaId = tiendaId;
        this.divisionId = divisionId;
        this.estado = estado;
        this.costoTotal = costoTotal;
        this.registradoPor = registradoPor;
        this.fechaRegistro = fechaRegistro;
    }

    /**
     * Aplica una transición de estado ya validada por el dominio y completa las columnas de auditoría
     * (quién y cuándo validó o aprobó, motivo de rechazo).
     */
    public void registrarTransicion(String estadoNuevo, Long usuarioId, String comentario, LocalDateTime fecha) {
        this.estado = estadoNuevo;
        switch (estadoNuevo) {
            case "VALIDADA" -> {
                this.validadoPor = usuarioId;
                this.fechaValidacion = fecha;
            }
            case "APROBADA" -> {
                this.aprobadoPor = usuarioId;
                this.fechaAprobacion = fecha;
            }
            case "RECHAZADA" -> this.motivoRechazo = comentario;
            default -> {
                // REGISTRADA no se alcanza por transición
            }
        }
    }

    public void agregarDetalle(MermaDetalleEntity detalle) {
        detalle.asignarMerma(this);
        detalles.add(detalle);
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Long getTiendaId() {
        return tiendaId;
    }

    public Long getDivisionId() {
        return divisionId;
    }

    public String getEstado() {
        return estado;
    }

    public BigDecimal getCostoTotal() {
        return costoTotal;
    }

    public Long getRegistradoPor() {
        return registradoPor;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public Long getValidadoPor() {
        return validadoPor;
    }

    public LocalDateTime getFechaValidacion() {
        return fechaValidacion;
    }

    public Long getAprobadoPor() {
        return aprobadoPor;
    }

    public LocalDateTime getFechaAprobacion() {
        return fechaAprobacion;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public Integer getVersion() {
        return version;
    }

    public List<MermaDetalleEntity> getDetalles() {
        return detalles;
    }
}
