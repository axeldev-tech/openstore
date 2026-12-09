package com.openstore.auth.application.port.out;

import java.util.Optional;

import com.openstore.auth.domain.model.UsuarioAcceso;

public interface UsuarioRepositoryPort {

    Optional<UsuarioAcceso> buscarPorUsername(String username);
}
