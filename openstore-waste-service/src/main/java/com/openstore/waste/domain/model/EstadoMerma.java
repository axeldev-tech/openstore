package com.openstore.waste.domain.model;

/** Flujo: REGISTRADA → VALIDADA → APROBADA; REGISTRADA o VALIDADA → RECHAZADA. */
public enum EstadoMerma {
    REGISTRADA,
    VALIDADA,
    APROBADA,
    RECHAZADA
}
