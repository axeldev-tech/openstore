
package com.openstore.replenishment.infrastructure.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.openstore.replenishment.application.port.in.DefinirLimitesUseCase;

class LimiteStockControllerTest {

    private DefinirLimitesUseCase useCase;
    private LimiteStockController controller;

    @BeforeEach
    void setUp() {

        useCase = mock(DefinirLimitesUseCase.class);
        controller = new LimiteStockController(useCase);

        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .subject("7")
                .claim("username", "mario")
                .claim("tiendaId", 1L)
                .claim("rol", "JEFE")
                .build();

        JwtAuthenticationToken authentication =
                new JwtAuthenticationToken(
                        jwt,
                        List.of(new SimpleGrantedAuthority("ROLE_JEFE"))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void tomaTiendaDelJwtYEnviaDatosAlCasoDeUso() {

        LimiteStockRequest request = new LimiteStockRequest(
                15L,
                new BigDecimal("10"),
                new BigDecimal("100")
        );

        var respuesta = controller.definirLimites(request);

        assertThat(respuesta.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        verify(useCase).definir(
                1L,
                15L,
                new BigDecimal("10"),
                new BigDecimal("100")
        );
    }

    @Test
    void rechazaUsuarioSinJwt() {

        SecurityContextHolder.clearContext();

        LimiteStockRequest request = new LimiteStockRequest(
                15L,
                BigDecimal.TEN,
                BigDecimal.TEN
        );

        assertThatThrownBy(() -> controller.definirLimites(request))
                .isInstanceOf(IllegalStateException.class);

        verifyNoInteractions(useCase);
    }
}
