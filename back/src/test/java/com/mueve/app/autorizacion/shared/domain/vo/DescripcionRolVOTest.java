package com.mueve.app.autorizacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DescripcionRolVOTest {

    @Test
    void debeNormalizarLaDescripcion() {
        assertThat(DescripcionRolVO.of("  Gestiona   la operación ").getValor()).isEqualTo("Gestiona la operación");
    }

    @Test
    void debeRechazarDescripcionesMuyCortasOVacias() {
        assertThatThrownBy(() -> DescripcionRolVO.of("abc")).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> DescripcionRolVO.of(" ")).isInstanceOf(ValorInvalidoException.class);
    }
}
