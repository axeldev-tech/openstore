package com.openstore.indicators.infrastructure.adapter.in.web;

import org.springframework.security.access.AccessDeniedException;

/**
 * HU10 – CA1: qué tienda puede consultar cada usuario. El JEFE solo ve la suya (se ignora lo que pida);
 * el GERENTE puede filtrar por tienda, o ver todas si no indica ninguna.
 */
final class AlcanceTienda {

    private AlcanceTienda() {
    }

    static Long resolver(String rol, Long tiendaDelUsuario, Long tiendaSolicitada) {
        if (esGerente(rol)) {
            return tiendaSolicitada;
        }
        if (tiendaDelUsuario == null) {
            // Si el token no trae tienda, se niega el acceso en vez de mostrar todas las tiendas.
            throw new AccessDeniedException("El usuario no tiene una tienda asignada");
        }
        return tiendaDelUsuario;
    }

    static boolean esGerente(String rol) {
        return rol != null && rol.replaceFirst("^ROLE_", "").equalsIgnoreCase("GERENTE");
    }
}
