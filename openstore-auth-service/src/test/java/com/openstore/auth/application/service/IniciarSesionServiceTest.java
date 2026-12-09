package com.openstore.auth.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.auth.application.port.in.IniciarSesionUseCase.SesionIniciada;
import com.openstore.auth.application.port.out.PasswordHasherPort;
import com.openstore.auth.application.port.out.TokenPort;
import com.openstore.auth.application.port.out.UsuarioRepositoryPort;
import com.openstore.auth.domain.exception.CredencialesInvalidasException;
import com.openstore.auth.domain.exception.TiendaNoAsignadaException;
import com.openstore.auth.domain.model.TiendaAsignada;
import com.openstore.auth.domain.model.UsuarioAcceso;

@ExtendWith(MockitoExtension.class)
class IniciarSesionServiceTest {

    private static final UsuarioAcceso JEFE = new UsuarioAcceso(3L, "jefe1", "hash", true, List.of(
            new TiendaAsignada(1L, "T001", "Tienda Centro", "JEFE", true),
            new TiendaAsignada(2L, "T002", "Tienda Norte", "SUPERVISOR", false)));

    @Mock
    private UsuarioRepositoryPort usuarios;
    @Mock
    private PasswordHasherPort passwordHasher;
    @Mock
    private TokenPort tokens;
    @InjectMocks
    private IniciarSesionService service;

    @Test
    void sinTiendaSolicitadaUsaLaPredeterminada() {
        when(usuarios.buscarPorUsername("jefe1")).thenReturn(Optional.of(JEFE));
        when(passwordHasher.coincide("OpenStore123!", "hash")).thenReturn(true);
        when(tokens.emitir(eq(3L), eq("jefe1"), eq(1L), eq("JEFE"), any())).thenReturn("jwt");

        SesionIniciada sesion = service.iniciar("jefe1", "OpenStore123!", null);

        assertThat(sesion.token()).isEqualTo("jwt");
        assertThat(sesion.rol()).isEqualTo("JEFE");
        assertThat(sesion.tiendas()).hasSize(2);
    }

    @Test
    void conTiendaSolicitadaUsaElRolDeEsaTienda() {
        when(usuarios.buscarPorUsername("jefe1")).thenReturn(Optional.of(JEFE));
        when(passwordHasher.coincide("OpenStore123!", "hash")).thenReturn(true);
        when(tokens.emitir(eq(3L), eq("jefe1"), eq(2L), eq("SUPERVISOR"), any())).thenReturn("jwt2");

        SesionIniciada sesion = service.iniciar("jefe1", "OpenStore123!", 2L);

        assertThat(sesion.tiendaId()).isEqualTo(2L);
        assertThat(sesion.rol()).isEqualTo("SUPERVISOR");
    }

    @Test
    void passwordIncorrectoLanzaCredencialesInvalidas() {
        when(usuarios.buscarPorUsername("jefe1")).thenReturn(Optional.of(JEFE));
        when(passwordHasher.coincide("mal", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.iniciar("jefe1", "mal", null))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void usuarioInexistenteLanzaCredencialesInvalidas() {
        when(usuarios.buscarPorUsername("nadie")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.iniciar("nadie", "x", null))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void tiendaNoAsignadaLanzaError() {
        when(usuarios.buscarPorUsername("jefe1")).thenReturn(Optional.of(JEFE));
        when(passwordHasher.coincide("OpenStore123!", "hash")).thenReturn(true);

        assertThatThrownBy(() -> service.iniciar("jefe1", "OpenStore123!", 99L))
                .isInstanceOf(TiendaNoAsignadaException.class);
    }
}
