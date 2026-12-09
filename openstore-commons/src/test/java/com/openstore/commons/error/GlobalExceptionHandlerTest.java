package com.openstore.commons.error;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void notFoundSeTraduceA404ConCodigo() {
        ProblemDetail pd = handler.notFound(new NotFoundException("PRODUCTO_NO_ENCONTRADO", "No existe el EAN 123"));

        assertThat(pd.getStatus()).isEqualTo(404);
        assertThat(pd.getTitle()).isEqualTo("PRODUCTO_NO_ENCONTRADO");
        assertThat(pd.getType().toString()).endsWith("/PRODUCTO_NO_ENCONTRADO");
    }

    @Test
    void reglaDeNegocioSeTraduceA422() {
        ProblemDetail pd = handler.businessRule(new BusinessRuleException("CANTIDAD_INVALIDA", "Cantidad decimal no permitida"));

        assertThat(pd.getStatus()).isEqualTo(422);
    }

    @Test
    void estadoInvalidoSeTraduceA409() {
        ProblemDetail pd = handler.invalidState(new InvalidStateException("TRANSICION_INVALIDA", "Ya validada"));

        assertThat(pd.getStatus()).isEqualTo(409);
    }

    @Test
    void noAutorizadoSeTraduceA401() {
        ProblemDetail pd = handler.unauthorized(new UnauthorizedException("CREDENCIALES_INVALIDAS", "Usuario o contraseña incorrectos"));

        assertThat(pd.getStatus()).isEqualTo(401);
    }

    @Test
    void dependenciaCaidaSeTraduceA503() {
        ProblemDetail pd = handler.dependency(new DependencyUnavailableException("CATALOGO_NO_DISPONIBLE", "Sin respuesta", null));

        assertThat(pd.getStatus()).isEqualTo(503);
    }
}
