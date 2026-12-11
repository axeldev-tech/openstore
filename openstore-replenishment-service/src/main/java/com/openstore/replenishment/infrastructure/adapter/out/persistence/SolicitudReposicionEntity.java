
package com.openstore.replenishment.infrastructure.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import com.openstore.replenishment.domain.model.SolicitudReposicion;

@Entity
@Table(name = "solicitud_reposicion")
public class SolicitudReposicionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(nullable = false, length = 20)
    private String origen;

    @Column(name = "creado_por")
    private Long creadoPor;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "gestionado_por")
    private Long gestionadoPor;

    @Column(name = "fecha_gestion")
    private LocalDateTime fechaGestion;

    @Column(name = "motivo_anulacion", length = 250)
    private String motivoAnulacion;

    @OneToMany(mappedBy = "solicitud",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<ReposicionDetalleEntity> detalles = new ArrayList<>();

    protected SolicitudReposicionEntity() {
    }

    public void actualizar(SolicitudReposicion solicitud) {

        this.tiendaId = solicitud.tiendaId();
        this.estado = solicitud.estado();
        this.origen = solicitud.origen();
        this.creadoPor = solicitud.creadoPor();
        this.fechaCreacion = solicitud.fechaCreacion();
        this.gestionadoPor = solicitud.gestionadoPor();
        this.fechaGestion = solicitud.fechaGestion();
        this.motivoAnulacion = solicitud.motivoAnulacion();

        for (SolicitudReposicion.Detalle detalle : solicitud.detalles()) {

            ReposicionDetalleEntity existente = detalles.stream()
                    .filter(d -> Objects.equals(
                            d.getProductoId(), detalle.productoId()))
                    .findFirst()
                    .orElse(null);

            if (existente == null) {
                detalles.add(new ReposicionDetalleEntity(this, detalle));
            } else {
                existente.actualizar(detalle);
            }
        }
    }

    public Long getId() {
        return id;
    }

    public Long getTiendaId() {
        return tiendaId;
    }

    public String getEstado() {
        return estado;
    }

    public String getOrigen() {
        return origen;
    }

    public Long getCreadoPor() {
        return creadoPor;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public Long getGestionadoPor() {
        return gestionadoPor;
    }

    public LocalDateTime getFechaGestion() {
        return fechaGestion;
    }

    public String getMotivoAnulacion() {
        return motivoAnulacion;
    }

    public List<ReposicionDetalleEntity> getDetalles() {
        return detalles;
    }
}
