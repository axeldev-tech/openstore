package com.openstore.replenishment.application.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.commons.error.BusinessRuleException;
import com.openstore.commons.error.NotFoundException;
import com.openstore.replenishment.application.port.in.GenerarSugerenciaUseCase;
import com.openstore.replenishment.application.port.out.LimiteStockRepositoryPort;
import com.openstore.replenishment.application.port.out.SolicitudReposicionRepositoryPort;
import com.openstore.replenishment.domain.model.LimiteStock;
import com.openstore.replenishment.domain.model.SolicitudReposicion;

@Service
public class GenerarSugerenciaService implements GenerarSugerenciaUseCase {

    private final LimiteStockRepositoryPort limites;
    private final SolicitudReposicionRepositoryPort solicitudes;

    public GenerarSugerenciaService(
            LimiteStockRepositoryPort limites,
            SolicitudReposicionRepositoryPort solicitudes) {
        this.limites = limites;
        this.solicitudes = solicitudes;
    }

    @Override
    @Transactional
    public void registrarAlerta(
            Long tiendaId, Long productoId, BigDecimal stockActual) {

        if (stockActual == null || stockActual.signum() < 0) {
            throw new BusinessRuleException(
                    "STOCK_ACTUAL_INVALIDO",
                    "El stock actual no puede ser negativo ni nulo");
        }

        LimiteStock limite = limites.buscarPorTiendaYProducto(
                tiendaId, productoId
        ).orElseThrow(() -> new NotFoundException(
                "LIMITE_NO_ENCONTRADO",
                "No existen límites para este producto"));

        if (stockActual.compareTo(limite.minimo()) >= 0) {
            throw new BusinessRuleException(
                    "STOCK_NO_BAJO_MINIMO",
                    "El stock no está por debajo del mínimo");
        }

        BigDecimal cantidadSugerida =
                limite.maximo().subtract(stockActual);

        SolicitudReposicion solicitud = solicitudes
                .buscarSugeridaAbierta(tiendaId)
                .map(actual -> actual.agregarOActualizarDetalle(
                        productoId, cantidadSugerida))
                .orElseGet(() -> SolicitudReposicion.nuevaSugerida(
                        tiendaId,
                        productoId,
                        cantidadSugerida,
                        LocalDateTime.now()
                ));

        solicitudes.guardar(solicitud);
    }
}