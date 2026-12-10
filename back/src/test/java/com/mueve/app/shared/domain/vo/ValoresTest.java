package com.mueve.app.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValoresTest {

    @Test
    void textoDebeRecortarYColapsarEspacios() {
        assertThat(Valores.texto("campo", "  Ana    María  ", 2, 50)).isEqualTo("Ana María");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void textoDebeRechazarValoresVacios(String vacio) {
        assertThatThrownBy(() -> Valores.texto("campo", vacio, 2, 50))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessage("campo: es obligatorio");
    }

    @Test
    void textoDebeRechazarLongitudFueraDeRango() {
        assertThatThrownBy(() -> Valores.texto("campo", "a", 2, 5))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessageContaining("entre 2 y 5");
        assertThatThrownBy(() -> Valores.texto("campo", "abcdef", 2, 5))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void textoOpcionalDebeDevolverNuloSiEstaVacio(String vacio) {
        assertThat(Valores.textoOpcional("campo", vacio, 10)).isNull();
    }

    @Test
    void textoOpcionalDebeRechazarTextoDemasiadoLargo() {
        assertThatThrownBy(() -> Valores.textoOpcional("campo", "abcdef", 5))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessage("campo: no puede superar 5 caracteres");
    }

    @Test
    void requeridoDevuelveElValorOExigeQueNoSeaNulo() {
        assertThat(Valores.requerido("campo", "x")).isEqualTo("x");
        assertThatThrownBy(() -> Valores.requerido("campo", null))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessage("campo: es obligatorio");
    }
}
