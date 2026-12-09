package com.openstore.auth.infrastructure.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

/** tiendaId es opcional: si no viene, se usa la tienda predeterminada del usuario. */
public record LoginRequest(@NotBlank String username, @NotBlank String password, Long tiendaId) {
}
