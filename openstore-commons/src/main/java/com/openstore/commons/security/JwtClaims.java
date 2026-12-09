package com.openstore.commons.security;

/** Nombres de los claims que viajan en el JWT de OpenStore. */
public final class JwtClaims {

    /** Identificador del usuario (claim estándar "sub"). */
    public static final String SUBJECT = "sub";
    public static final String USERNAME = "username";
    /** Tienda activa con la que el usuario inició sesión. */
    public static final String TIENDA_ID = "tiendaId";
    /** Rol del usuario en la tienda activa: OPERADOR, SUPERVISOR, JEFE o GERENTE. */
    public static final String ROL = "rol";

    private JwtClaims() {
    }
}
