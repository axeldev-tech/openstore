package com.openstore.waste.application.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.waste.application.port.in.RegistrarMermaUseCase;
import com.openstore.waste.application.port.out.CatalogoPort;
import com.openstore.waste.application.port.out.CatalogoPort.MotivoInfo;
import com.openstore.waste.application.port.out.CatalogoPort.ProductoInfo;
import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaSinLineasException;
import com.openstore.waste.domain.exception.MotivoNoPermitidoException;
import com.openstore.waste.domain.model.LineaMerma;
import com.openstore.waste.domain.model.Merma;

/**
 * Caso de uso HU03. Patrón a seguir en las demás HU:
 * 1) obtener datos externos por puertos de salida, 2) aplicar reglas en el dominio, 3) persistir por puerto.
 */
@Service
public class RegistrarMermaService implements RegistrarMermaUseCase {

    private final CatalogoPort catalogo;
    private final MermaRepositoryPort mermas;
    private final Clock clock;

    public RegistrarMermaService(CatalogoPort catalogo, MermaRepositoryPort mermas, Clock clock) {
        this.catalogo = catalogo;
        this.mermas = mermas;
        this.clock = clock;
    }

    @Override
    @Transactional
    public MermaRegistrada registrar(RegistrarMermaCommand command) {
        if (command.lineas() == null || command.lineas().isEmpty()) {
            throw new MermaSinLineasException();
        }
        Map<Long, MotivoInfo> motivosPermitidos = catalogo.motivosDeDivision(command.divisionId()).stream()
                .collect(Collectors.toMap(MotivoInfo::id, Function.identity()));

        List<LineaMerma> lineas = command.lineas().stream()
                .map(linea -> crearLinea(linea, command.divisionId(), motivosPermitidos))
                .toList();

        Merma merma = Merma.registrar(mermas.siguienteCodigo(), command.tiendaId(), command.divisionId(),
                command.usuarioId(), lineas, LocalDateTime.now(clock));
        Merma guardada = mermas.guardar(merma);

        return new MermaRegistrada(guardada.getId(), guardada.getCodigo(), guardada.getEstado().name(),
                guardada.costoTotal(), guardada.getLineas().size());
    }

    private LineaMerma crearLinea(LineaCommand linea, Long divisionId, Map<Long, MotivoInfo> motivosPermitidos) {
        MotivoInfo motivo = motivosPermitidos.get(linea.motivoId());
        if (motivo == null) {
            throw new MotivoNoPermitidoException(linea.motivoId(), divisionId);
        }
        ProductoInfo producto = catalogo.buscarProducto(linea.ean(), linea.sku());
        return LineaMerma.crear(producto.id(), producto.sku(), producto.descripcion(), producto.unidadMedida(),
                producto.admiteDecimales(), producto.costoUnitario(), motivo.id(), motivo.requiereLote(),
                linea.cantidad(), linea.lote(), linea.observacion());
    }
}
