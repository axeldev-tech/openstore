package com.openstore.indicators.infrastructure.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

class AlcanceTiendaTest {

    @Test
    void elJefeSoloVeSuTiendaAunqueSolicitaOtra() {
        assertThat(AlcanceTienda.resolver("JEFE", 1L, 2L)).isEqualTo(1L);
        assertThat(AlcanceTienda.resolver("JEFE", 1L, null)).isEqualTo(1L);
    }

    @Test
    void elGerentePuedeFiltrarPorTienda() {
        assertThat(AlcanceTienda.resolver("GERENTE", 1L, 2L)).isEqualTo(2L);
    }

    @Test
    void elGerenteSinFiltroVeTodasLasTiendas() {
        assertThat(AlcanceTienda.resolver("GERENTE", 1L, null)).isNull();
    }

    @Test
    void elRolSeReconoceConOSinPrefijoRole() {
        assertThat(AlcanceTienda.esGerente("ROLE_GERENTE")).isTrue();
        assertThat(AlcanceTienda.esGerente("gerente")).isTrue();
        assertThat(AlcanceTienda.esGerente("JEFE")).isFalse();
        assertThat(AlcanceTienda.esGerente(null)).isFalse();
    }

    @Test
    void unJefeSinTiendaEnElTokenNoPuedeConsultarNada() {
        assertThatThrownBy(() -> AlcanceTienda.resolver("JEFE", null, null)).isInstanceOf(AccessDeniedException.class);
    }
}
