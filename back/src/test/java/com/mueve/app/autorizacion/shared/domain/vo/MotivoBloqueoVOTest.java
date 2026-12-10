package com.mueve.app.autorizacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MotivoBloqueoVOTest {

    @Test
    void debeNormalizarElMotivo() {
        assertThat(MotivoBloqueoVO.of("  Suplantación   de identidad ").getValor()).isEqualTo("Suplantación de identidad");
    }

    @Test
    void debeRechazarMotivosMuyCortosOVacios() {
        assertThatThrownBy(() -> MotivoBloqueoVO.of("no")).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> MotivoBloqueoVO.of(" ")).isInstanceOf(ValorInvalidoException.class);
    }
}
