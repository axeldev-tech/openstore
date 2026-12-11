package com.openstore.inventory.infrastructure.adapter.in.web;

import java.net.URI;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Dos peticiones con la misma referencia llegaron a la vez: una gana y la otra choca con el índice único
 * uk_movimiento_referencia. Se responde 409 (el descuento ya se aplicó una vez) en lugar de 500.
 */
@RestControllerAdvice
public class InventarioExceptionHandler {

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    public ProblemDetail conflicto(RuntimeException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "El movimiento ya se está registrando en otra petición");
        problem.setType(URI.create("https://openstore.dev/errors/MOVIMIENTO_CONCURRENTE"));
        problem.setTitle("MOVIMIENTO_CONCURRENTE");
        return problem;
    }
}
