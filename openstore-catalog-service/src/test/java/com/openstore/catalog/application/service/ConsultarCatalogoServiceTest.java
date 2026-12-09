package com.openstore.catalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openstore.catalog.application.port.out.CatalogoRepositoryPort;
import com.openstore.catalog.domain.exception.ProductoNoEncontradoException;
import com.openstore.catalog.domain.model.Producto;
import com.openstore.commons.error.BusinessRuleException;

@ExtendWith(MockitoExtension.class)
class ConsultarCatalogoServiceTest {

    private static final Producto PLATANO =
            new Producto(1L, "100001", "Plátano de seda x kg", "KG", true, new BigDecimal("2.5000"));

    @Mock
    private CatalogoRepositoryPort repository;

    @InjectMocks
    private ConsultarCatalogoService service;

    @Test
    void buscaPorEanCuandoViene() {
        when(repository.buscarPorEan("7750000000011")).thenReturn(Optional.of(PLATANO));

        assertThat(service.buscarProducto(" 7750000000011 ", "999")).isEqualTo(PLATANO);
        verify(repository, never()).buscarPorSku("999");
    }

    @Test
    void buscaPorSkuSiNoHayEan() {
        when(repository.buscarPorSku("100001")).thenReturn(Optional.of(PLATANO));

        assertThat(service.buscarProducto(null, "100001")).isEqualTo(PLATANO);
    }

    @Test
    void eanInexistenteLanzaNoEncontrado() {
        when(repository.buscarPorEan("123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarProducto("123", null))
                .isInstanceOf(ProductoNoEncontradoException.class);
    }

    @Test
    void sinEanNiSkuLanzaReglaDeNegocio() {
        assertThatThrownBy(() -> service.buscarProducto(" ", null))
                .isInstanceOf(BusinessRuleException.class);
    }
}
