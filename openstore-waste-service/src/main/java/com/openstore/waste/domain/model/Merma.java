package com.openstore.waste.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.openstore.waste.domain.exception.MermaSinLineasException;

/**
 * Agregado Merma. Contiene las reglas del flujo; no sabe nada de Spring, JPA ni HTTP.
 *
 * <p>HU03 (referencia) implementa {@link #registrar}. HU04 y HU05 agregan aquí validar(), aprobar() y rechazar(),
 * cada uno verificando el estado actual y anotando un {@link CambioEstado}.
 */
public class Merma {

    private Long id;
    private final String codigo;
    private final Long tiendaId;
    private final Long divisionId;
    private EstadoMerma estado;
    private final List<LineaMerma> lineas;
    private final Long registradoPor;
    private final LocalDateTime fechaRegistro;
    private final Integer version;
    /** Cambios de estado ocurridos en esta operación, pendientes de guardar en el historial. */
    private final List<CambioEstado> cambiosPendientes = new ArrayList<>();

    private Merma(Long id, String codigo, Long tiendaId, Long divisionId, EstadoMerma estado, List<LineaMerma> lineas,
                  Long registradoPor, LocalDateTime fechaRegistro, Integer version) {
        this.id = id;
        this.codigo = codigo;
        this.tiendaId = tiendaId;
        this.divisionId = divisionId;
        this.estado = estado;
        this.lineas = List.copyOf(lineas);
        this.registradoPor = registradoPor;
        this.fechaRegistro = fechaRegistro;
        this.version = version;
    }

    /** HU03: registra una merma nueva en estado REGISTRADA con todas sus líneas en una sola operación. */
    public static Merma registrar(String codigo, Long tiendaId, Long divisionId, Long usuarioId,
                                  List<LineaMerma> lineas, LocalDateTime ahora) {
        if (lineas == null || lineas.isEmpty()) {
            throw new MermaSinLineasException();
        }
        Merma merma = new Merma(null, codigo, tiendaId, divisionId, EstadoMerma.REGISTRADA, lineas, usuarioId, ahora, null);
        merma.cambiosPendientes.add(new CambioEstado(null, EstadoMerma.REGISTRADA, usuarioId, null, ahora));
        return merma;
    }

    /** Reconstruye una merma ya guardada (lo usa el adaptador de persistencia). */
    public static Merma reconstituir(Long id, String codigo, Long tiendaId, Long divisionId, EstadoMerma estado,
                                     List<LineaMerma> lineas, Long registradoPor, LocalDateTime fechaRegistro,
                                     Integer version) {
        return new Merma(id, codigo, tiendaId, divisionId, estado, lineas, registradoPor, fechaRegistro, version);
    }

    public BigDecimal costoTotal() {
        return lineas.stream().map(LineaMerma::costo).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean perteneceA(Long tiendaId) {
        return this.tiendaId.equals(tiendaId);
    }

    public List<CambioEstado> cambiosPendientes() {
        return List.copyOf(cambiosPendientes);
    }

    public void asignarId(Long id) {
        this.id = id;
        this.cambiosPendientes.clear();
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

    public EstadoMerma getEstado() {
        return estado;
    }

    public List<LineaMerma> getLineas() {
        return lineas;
    }

    public Long getRegistradoPor() {
        return registradoPor;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public Integer getVersion() {
        return version;
    }
}
