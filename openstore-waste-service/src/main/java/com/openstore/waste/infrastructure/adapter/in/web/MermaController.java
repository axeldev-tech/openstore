package com.openstore.waste.infrastructure.adapter.in.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.commons.security.CurrentUser;
import com.openstore.waste.application.port.in.AprobarMermaUseCase;
import com.openstore.waste.application.port.in.ConsultarMermasUseCase;
import com.openstore.waste.application.port.in.ConsultarMermasUseCase.MermaDetalle;
import com.openstore.waste.application.port.in.ConsultarMermasUseCase.MermaResumen;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.LineaCommand;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.MermaRegistrada;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.RegistrarMermaCommand;
import com.openstore.waste.application.port.in.ValidarMermaUseCase;

import jakarta.validation.Valid;

/**
 * Adaptador de entrada REST. Solo traduce HTTP ↔ caso de uso: no contiene reglas de negocio.
 * La tienda y el usuario siempre salen del JWT (CurrentUser), nunca del cuerpo de la petición.
 * HU11 agrega aquí GET /{id}/historial.
 */
@RestController
@RequestMapping("/api/waste/mermas")
public class MermaController {

    private final RegistrarMermaUseCase registrarMerma;
    private final ValidarMermaUseCase validarMerma;
    private final AprobarMermaUseCase aprobarMerma;
    private final ConsultarMermasUseCase consultarMermas;

    public MermaController(RegistrarMermaUseCase registrarMerma, ValidarMermaUseCase validarMerma,
                           AprobarMermaUseCase aprobarMerma, ConsultarMermasUseCase consultarMermas) {
        this.registrarMerma = registrarMerma;
        this.validarMerma = validarMerma;
        this.aprobarMerma = aprobarMerma;
        this.consultarMermas = consultarMermas;
    }

    /** HU03. */
    @PostMapping
    @PreAuthorize("hasAnyRole('OPERADOR', 'SUPERVISOR', 'JEFE')")
    public ResponseEntity<MermaRegistrada> registrar(@Valid @RequestBody RegistrarMermaRequest request) {
        CurrentUser usuario = CurrentUser.get();
        RegistrarMermaCommand command = new RegistrarMermaCommand(
                usuario.tiendaId(),
                request.divisionId(),
                usuario.usuarioId(),
                request.lineas().stream()
                        .map(l -> new LineaCommand(l.ean(), l.sku(), l.motivoId(), l.cantidad(), l.lote(), l.observacion()))
                        .toList());

        MermaRegistrada registrada = registrarMerma.registrar(command);
        return ResponseEntity.created(URI.create("/api/waste/mermas/" + registrada.id())).body(registrada);
    }

    /** Bandeja (HU04/HU05): mermas de la tienda del usuario, opcionalmente filtradas por estado. */
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'JEFE')")
    public List<MermaResumen> listar(@RequestParam(required = false) String estado) {
        return consultarMermas.listar(CurrentUser.get().tiendaId(), estado);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERADOR', 'SUPERVISOR', 'JEFE')")
    public MermaDetalle detalle(@PathVariable Long id) {
        return consultarMermas.detalle(id, CurrentUser.get().tiendaId());
    }

    /** HU04: REGISTRADA → VALIDADA. */
    @PatchMapping("/{id}/validar")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<Void> validar(@PathVariable Long id,
                                        @Valid @RequestBody(required = false) ValidarMermaRequest request) {
        CurrentUser usuario = CurrentUser.get();
        validarMerma.validar(id, usuario.usuarioId(), usuario.tiendaId(), request == null ? null : request.comentario());
        return ResponseEntity.noContent().build();
    }

    /** HU05: VALIDADA → APROBADA y descuento de stock en inventory-service. */
    @PatchMapping("/{id}/aprobar")
    @PreAuthorize("hasRole('JEFE')")
    public ResponseEntity<Void> aprobar(@PathVariable Long id) {
        CurrentUser usuario = CurrentUser.get();
        aprobarMerma.aprobar(id, usuario.usuarioId(), usuario.tiendaId());
        return ResponseEntity.noContent().build();
    }

    /**
     * Rechazo: el SUPERVISOR rechaza mermas REGISTRADAS (HU04) y el JEFE rechaza mermas VALIDADAS (HU05).
     * Cada caso de uso verifica el estado que le corresponde.
     */
    @PatchMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'JEFE')")
    public ResponseEntity<Void> rechazar(@PathVariable Long id, @Valid @RequestBody RechazarMermaRequest request) {
        CurrentUser usuario = CurrentUser.get();
        switch (usuario.rol()) {
            case "SUPERVISOR" -> validarMerma.rechazar(id, usuario.usuarioId(), usuario.tiendaId(), request.motivo());
            case "JEFE" -> aprobarMerma.rechazar(id, usuario.usuarioId(), usuario.tiendaId(), request.motivo());
            default -> throw new AccessDeniedException("Rol sin permiso para rechazar mermas");
        }
        return ResponseEntity.noContent().build();
    }
}
