package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdentificadorGoogleVOTest {

    @Test
    void conservaElIdentificador() {
        assertThat(IdentificadorGoogleVO.of("110169484474386276334").getValor()).isEqualTo("110169484474386276334");
        assertThat(IdentificadorGoogleVO.of("123")).isEqualTo(IdentificadorGoogleVO.of("123"));
    }

    @Test
    void esObligatorioYNoSuperaLos255Caracteres() {
        assertThatThrownBy(() -> IdentificadorGoogleVO.of(" ")).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> IdentificadorGoogleVO.of("1".repeat(256))).isInstanceOf(ValorInvalidoException.class);
    }
}
