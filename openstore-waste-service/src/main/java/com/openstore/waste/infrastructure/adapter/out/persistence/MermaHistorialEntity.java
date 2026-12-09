package com.openstore.waste.infrastructure.adapter.out.persistence;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "merma_historial")
public class MermaHistorialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "merma_id", nullable = false)
    private Long mermaId;

    @Column(name = "estado_anterior")
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false)
    private String estadoNuevo;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    private String comentario;

    @Column(nullable = false)
    private LocalDateTime fecha;

    protected MermaHistorialEntity() {
    }

    public MermaHistorialEntity(Long mermaId, String estadoAnterior, String estadoNuevo, Long usuarioId,
                                String comentario, LocalDateTime fecha) {
        this.mermaId = mermaId;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.usuarioId = usuarioId;
        this.comentario = comentario;
        this.fecha = fecha;
    }

    public Long getMermaId() {
        return mermaId;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getComentario() {
        return comentario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
