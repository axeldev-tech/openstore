package com.openstore.auth.infrastructure.adapter.in.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.auth.application.port.in.IniciarSesionUseCase;
import com.openstore.auth.application.port.in.IniciarSesionUseCase.SesionIniciada;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final IniciarSesionUseCase iniciarSesion;

    public AuthController(IniciarSesionUseCase iniciarSesion) {
        this.iniciarSesion = iniciarSesion;
    }

    /** Ruta pública (openstore.security.public-paths en application.yml). */
    @PostMapping("/login")
    public SesionIniciada login(@Valid @RequestBody LoginRequest request) {
        return iniciarSesion.iniciar(request.username(), request.password(), request.tiendaId());
    }
}
