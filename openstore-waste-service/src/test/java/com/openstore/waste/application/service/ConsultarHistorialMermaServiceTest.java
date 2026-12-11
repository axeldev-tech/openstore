package com.openstore.waste.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.waste.application.port.in.ConsultarHistorialMermaUseCase.EventoHistorial;
import com.openstore.waste.application.port.out.MermaHistorialPort;
import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;
import com.openstore.waste.domain.model.CambioEstado;
import com.openstore.waste.domain.model.EstadoMerma;
import com.openstore.waste.domain.model.Merma;

@ExtendWith(MockitoExtension.class)
class ConsultarHistorialMermaServiceTest {

    private static final LocalDateTime LUNES = LocalDateTime.parse("2026-12-07T10:00:00");

    @Mock
    private MermaRepositoryPort mermas;
    @Mock
    private MermaHistorialPort historial;

    private ConsultarHistorialMermaService service;

    @BeforeEach
    void setUp() {
        service = new ConsultarHistorialMermaService(mermas, historial);
    }

    private Merma mermaDeLaTienda(Long tiendaId) {
        return Merma.reconstituir(10L, "MER-2026-000001", tiendaId, 3L, EstadoMerma.VALIDADA, List.of(), 7L, LUNES, 0);
    }

    @Test
    void devuelveLosEventosEnElOrdenEnQueLosEntregaElPuerto() {
        when(mermas.buscarPorId(10L)).thenReturn(Optional.of(mermaDeLaTienda(1L)));
        when(historial.consultar(10L)).thenReturn(List.of(
                new CambioEstado(null, EstadoMerma.REGISTRADA, 7L, null, LUNES),
                new CambioEstado(EstadoMerma.REGISTRADA, EstadoMerma.VALIDADA, 8L, "Conforme", LUNES.plusHours(2))));

        List<EventoHistorial> eventos = service.consultar(10L, 1L);

        assertThat(eventos).containsExactly(
                new EventoHistorial(null, "REGISTRADA", 7L, null, LUNES),
                new EventoHistorial("REGISTRADA", "VALIDADA", 8L, "Conforme", LUNES.plusHours(2)));
    }

    @Test
    void unaMermaDeOtraTiendaSeResponde404SinConsultarElHistorial() {
        when(mermas.buscarPorId(10L)).thenReturn(Optional.of(mermaDeLaTienda(2L)));

        assertThatThrownBy(() -> service.consultar(10L, 1L)).isInstanceOf(MermaNoEncontradaException.class);
        verifyNoInteractions(historial);
    }

    @Test
    void unaMermaInexistenteSeResponde404() {
        when(mermas.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consultar(99L, 1L)).isInstanceOf(MermaNoEncontradaException.class);
        verifyNoInteractions(historial);
    }
}
