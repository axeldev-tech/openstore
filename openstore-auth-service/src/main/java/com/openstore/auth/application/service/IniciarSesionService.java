package com.openstore.auth.application.service;

import java.time.Duration;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.auth.application.port.in.IniciarSesionUseCase;
import com.openstore.auth.application.port.out.PasswordHasherPort;
import com.openstore.auth.application.port.out.TokenPort;
import com.openstore.auth.application.port.out.UsuarioRepositoryPort;
import com.openstore.auth.domain.exception.CredencialesInvalidasException;
import com.openstore.auth.domain.exception.TiendaNoAsignadaException;
import com.openstore.auth.domain.model.TiendaAsignada;
import com.openstore.auth.domain.model.UsuarioAcceso;

@Service
public class IniciarSesionService implements IniciarSesionUseCase {

    static final Duration VIGENCIA_TOKEN = Duration.ofHours(8);

    private final UsuarioRepositoryPort usuarios;
    private final PasswordHasherPort passwordHasher;
    private final TokenPort tokens;

    public IniciarSesionService(UsuarioRepositoryPort usuarios, PasswordHasherPort passwordHasher, TokenPort tokens) {
        this.usuarios = usuarios;
        this.passwordHasher = passwordHasher;
        this.tokens = tokens;
    }

    @Override
    @Transactional(readOnly = true)
    public SesionIniciada iniciar(String username, String password, Long tiendaId) {
        UsuarioAcceso usuario = usuarios.buscarPorUsername(username)
                .filter(UsuarioAcceso::activo)
                .orElseThrow(CredencialesInvalidasException::new);

        // TODO(HU01): validar bloqueado_hasta, incrementar intentos_fallidos y bloquear 15 min al quinto intento.
        if (!passwordHasher.coincide(password, usuario.passwordHash())) {
            throw new CredencialesInvalidasException();
        }

        TiendaAsignada tienda = usuario.elegirTienda(tiendaId).orElseThrow(TiendaNoAsignadaException::new);
        String token = tokens.emitir(usuario.usuarioId(), usuario.username(), tienda.tiendaId(), tienda.rol(), VIGENCIA_TOKEN);

        return new SesionIniciada(token, VIGENCIA_TOKEN.toSeconds(), tienda.tiendaId(), tienda.rol(),
                usuario.tiendas().stream()
                        .map(t -> new TiendaDisponible(t.tiendaId(), t.codigo(), t.nombre(), t.rol()))
                        .toList());
    }
}
