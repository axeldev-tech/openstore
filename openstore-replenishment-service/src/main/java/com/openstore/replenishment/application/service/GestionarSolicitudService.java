
package com.openstore.replenishment.application.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.openstore.commons.error.BusinessRuleException;
import com.openstore.commons.error.InvalidStateException;
import com.openstore.commons.error.NotFoundException;
import com.openstore.replenishment.application.port.in.GestionarSolicitudUseCase;
import com.openstore.replenishment.application.port.out.SolicitudReposicionRepositoryPort;
import com.openstore.replenishment.domain.model.SolicitudReposicion;

@Service
public class GestionarSolicitudService implements GestionarSolicitudUseCase {

    private final SolicitudReposicionRepositoryPort repository;

    public GestionarSolicitudService(
            SolicitudReposicionRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudReposicion> listar(Long tiendaId) {
        return repository.listarPorTienda(tiendaId);
    }

    @Override
    @Transactional
    public void aprobar(
            Long solicitudId,
            Long tiendaId,
            Long usuarioId,
            Map<Long, BigDecimal> cantidadesPorProducto) {

        SolicitudReposicion solicitud = buscar(solicitudId, tiendaId);

        if (!"SUGERIDA".equals(solicitud.estado())) {
            throw new InvalidStateException(
                    "SOLICITUD_NO_GESTIONABLE",
                    "La solicitud ya fue gestionada");
        }

        try {
            SolicitudReposicion aprobada = solicitud.aprobar(
                    cantidadesPorProducto,
                    usuarioId,
                    LocalDateTime.now());

            repository.guardar(aprobada);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    @Transactional
    public void anular(
            Long solicitudId,
            Long tiendaId,
            Long usuarioId,
            String motivo) {

        SolicitudReposicion solicitud = buscar(solicitudId, tiendaId);

        if (!"SUGERIDA".equals(solicitud.estado())) {
            throw new InvalidStateException(
                    "SOLICITUD_NO_ANULABLE",
                    "Solo se pueden anular solicitudes sugeridas");
        }

        if (motivo == null || motivo.isBlank()) {
            throw new BusinessRuleException(
                    "MOTIVO_REQUERIDO",
                    "Debe indicar el motivo de anulación");
        }

        SolicitudReposicion anulada = solicitud.anular(
                usuarioId, motivo, LocalDateTime.now());

        repository.guardar(anulada);
    }

    private SolicitudReposicion buscar(Long solicitudId, Long tiendaId) {

        return repository.buscarPorIdYTienda(solicitudId, tiendaId)
                .orElseThrow(() -> new NotFoundException(
                        "SOLICITUD_NO_ENCONTRADA",
                        "No existe la solicitud en esta tienda"));
    }
}
