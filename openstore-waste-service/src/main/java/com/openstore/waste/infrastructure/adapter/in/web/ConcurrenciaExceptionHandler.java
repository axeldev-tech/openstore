package com.openstore.waste.infrastructure.adapter.in.web;

import java.net.URI;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Dos usuarios cambiaron la misma merma a la vez (por ejemplo, doble clic en "Aprobar"):
 * la columna version lo detecta y la segunda petición recibe 409 en lugar de un 500.
 */
@RestControllerAdvice
public class ConcurrenciaExceptionHandler {

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail conflicto(OptimisticLockingFailureException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Otro usuario modificó la merma al mismo tiempo. Actualice la bandeja e intente de nuevo.");
        problem.setType(URI.create("https://openstore.dev/errors/MODIFICACION_CONCURRENTE"));
        problem.setTitle("MODIFICACION_CONCURRENTE");
        return problem;
    }
}
