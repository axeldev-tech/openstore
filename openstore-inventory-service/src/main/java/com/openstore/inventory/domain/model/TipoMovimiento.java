package com.openstore.inventory.domain.model;

/**
 * Tipos de movimiento del kardex y su efecto en el stock (signo).
 * MERMA lo usa HU05; los ajustes los usará HU06.
 */
public enum TipoMovimiento {
    MERMA(-1),
    AJUSTE_ENTRADA(1),
    AJUSTE_SALIDA(-1);

    private final int signo;

    TipoMovimiento(int signo) {
        this.signo = signo;
    }

    public int signo() {
        return signo;
    }
}
