package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NombreUsuarioVOTest {

    @ParameterizedTest
    @ValueSource(strings = {"Ana", "José Pérez", "O'Connor", "Ma. Fernanda", "Jean-Luc"})
    void debeAceptarNombresValidos(String nombre) {
        assertThat(NombreUsuarioVO.of(nombre).getValor()).isEqualTo(nombre);
    }

    @Test
    void debeNormalizarEspacios() {
        assertThat(NombreUsuarioVO.of("  Ana   María ").getValor()).isEqualTo("Ana María");
    }

    @Test
    void debeRechazarNulo() {
        assertThatThrownBy(() -> NombreUsuarioVO.of(null))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("nombre");
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "123", "Ana3", "-Ana", "Ana@"})
    void debeRechazarNombresInvalidos(String nombre) {
        assertThatThrownBy(() -> NombreUsuarioVO.of(nombre)).isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void debeRechazarNombresDeMasDe50Caracteres() {
        assertThatThrownBy(() -> NombreUsuarioVO.of("a".repeat(NombreUsuarioVO.MAX + 1)))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void dosNombresConElMismoValorSonIguales() {
        assertThat(NombreUsuarioVO.of("Ana")).isEqualTo(NombreUsuarioVO.of(" Ana "));
    }
}
