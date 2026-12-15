package com.mueve.app.autorizacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NombreRolVOTest {

    @Test
    void debeNormalizarComoCodigoEnMayusculasSinTildes() {
        assertThat(NombreRolVO.of("  conductor  líder ").getValor()).isEqualTo("CONDUCTOR_LIDER");
        assertThat(NombreRolVO.of("soporte-nivel-2").getValor()).isEqualTo("SOPORTE_NIVEL_2");
    }

    @Test
    void dosNombresNormalizadosIgualesSonElMismoNombre() {
        assertThat(NombreRolVO.of("Administrador")).isEqualTo(NombreRolVO.of("ADMINISTRADOR"));
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "ab", "2DO_NIVEL", "ROL$ESPECIAL", "_ROL"})
    void debeRechazarNombresInvalidos(String nombre) {
        assertThatThrownBy(() -> NombreRolVO.of(nombre)).isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void debeRechazarNombresDemasiadoLargos() {
        assertThatThrownBy(() -> NombreRolVO.of("A".repeat(NombreRolVO.MAX + 1)))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void debeRechazarNulo() {
        assertThatThrownBy(() -> NombreRolVO.of(null)).isInstanceOf(ValorInvalidoException.class);
    }
}
