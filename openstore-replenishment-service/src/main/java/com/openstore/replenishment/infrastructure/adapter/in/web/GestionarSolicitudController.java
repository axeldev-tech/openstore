
package com.openstore.replenishment.infrastructure.adapter.in.web;

import java.util.List;
import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.openstore.commons.security.CurrentUser;
import com.openstore.commons.error.BusinessRuleException;
import com.openstore.replenishment.application.port.in.GestionarSolicitudUseCase;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/replenishment/solicitudes")
@PreAuthorize("hasRole('JEFE')")
public class GestionarSolicitudController {

    private final GestionarSolicitudUseCase gestionarSolicitud;

    public GestionarSolicitudController(
            GestionarSolicitudUseCase gestionarSolicitud) {
        this.gestionarSolicitud = gestionarSolicitud;
    }

    @GetMapping
    public ResponseEntity<List<SolicitudReposicionResponse>> listar() {

        CurrentUser usuario = CurrentUser.get();

        List<SolicitudReposicionResponse> respuesta =
                gestionarSolicitud.listar(usuario.tiendaId())
                        .stream()
                        .map(SolicitudReposicionResponse::desde)
                        .toList();

        return ResponseEntity.ok(respuesta);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> gestionar(
            @PathVariable Long id,
            @Valid @RequestBody GestionarSolicitudRequest request) {

        CurrentUser usuario = CurrentUser.get();

        String accion = request.accion().toUpperCase(Locale.ROOT);

        switch (accion) {
            case "APROBAR" -> gestionarSolicitud.aprobar(
                    id,
                    usuario.tiendaId(),
                    usuario.usuarioId(),
                    request.cantidadesPorProducto());

            case "ANULAR" -> gestionarSolicitud.anular(
                    id,
                    usuario.tiendaId(),
                    usuario.usuarioId(),
                    request.motivo());

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La acción debe ser APROBAR o ANULAR");
        }

        return ResponseEntity.noContent().build();
    }
}
