package com.openstore.waste.application.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.commons.error.BusinessRuleException;
import com.openstore.waste.application.port.in.ConsultarMermasUseCase;
import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;
import com.openstore.waste.domain.model.EstadoMerma;
import com.openstore.waste.domain.model.LineaMerma;
import com.openstore.waste.domain.model.Merma;

/** Consultas de la bandeja (solo lectura). */
@Service
public class ConsultarMermasService implements ConsultarMermasUseCase {

    private final MermaRepositoryPort mermas;

    public ConsultarMermasService(MermaRepositoryPort mermas) {
        this.mermas = mermas;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MermaResumen> listar(Long tiendaId, String estado) {
        return mermas.buscarPorTienda(tiendaId, aEstado(estado)).stream()
                .map(m -> new MermaResumen(m.getId(), m.getCodigo(), m.getDivisionId(), m.getEstado().name(),
                        m.costoTotal(), m.getLineas().size(), m.getRegistradoPor(), m.getFechaRegistro()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MermaDetalle detalle(Long mermaId, Long tiendaId) {
        Merma m = mermas.buscarPorId(mermaId)
                .filter(merma -> merma.perteneceA(tiendaId))
                .orElseThrow(() -> new MermaNoEncontradaException(mermaId));
        return new MermaDetalle(m.getId(), m.getCodigo(), m.getDivisionId(), m.getEstado().name(), m.costoTotal(),
                m.getRegistradoPor(), m.getFechaRegistro(), m.getLineas().stream().map(this::aDetalle).toList());
    }

    private LineaDetalle aDetalle(LineaMerma l) {
        return new LineaDetalle(l.productoId(), l.sku(), l.descripcion(), l.motivoId(), l.cantidad(),
                l.unidadMedida(), l.costoUnitario(), l.costo(), l.lote(), l.observacion());
    }

    private static EstadoMerma aEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            return null;
        }
        try {
            return EstadoMerma.valueOf(estado.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("ESTADO_INVALIDO", "Estado de merma desconocido: " + estado);
        }
    }
}
