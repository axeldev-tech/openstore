package com.openstore.auth.application.port.in;

import java.util.List;

/**
 * Base técnica de HU01: emite el JWT con la tienda activa y el rol del usuario en esa tienda.
 * TODO(HU01, Onil): bloqueo tras 5 intentos fallidos durante 15 minutos y tests de borde.
 */
public interface IniciarSesionUseCase {

    SesionIniciada iniciar(String username, String password, Long tiendaId);

    /** tiendas: todas las asignadas, para que el frontend muestre el selector si hay más de una. */
    record SesionIniciada(String token, long expiraEnSegundos, Long tiendaId, String rol, List<TiendaDisponible> tiendas) {
    }

    record TiendaDisponible(Long id, String codigo, String nombre, String rol) {
    }
}
