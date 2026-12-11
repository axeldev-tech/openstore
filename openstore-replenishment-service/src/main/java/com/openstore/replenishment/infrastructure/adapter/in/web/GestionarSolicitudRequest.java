
package com.openstore.replenishment.infrastructure.adapter.in.web;

import java.math.BigDecimal;
import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GestionarSolicitudRequest(

        @NotBlank
        String accion,

        Map<Long, BigDecimal> cantidadesPorProducto,

        @Size(max = 250)
        String motivo

) {
}
