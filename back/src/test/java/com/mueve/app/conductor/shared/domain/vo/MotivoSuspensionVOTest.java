package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MotivoSuspensionVOTest {

    @Test
    void normalizaYValidaLongitud() {
        assertThat(MotivoSuspensionVO.of("  Licencia   en revisión ").getValor()).isEqualTo("Licencia en revisión");
        assertThatThrownBy(() -> MotivoSuspensionVO.of("x")).isInstanceOf(ValorInvalidoException.class);
    }
}
