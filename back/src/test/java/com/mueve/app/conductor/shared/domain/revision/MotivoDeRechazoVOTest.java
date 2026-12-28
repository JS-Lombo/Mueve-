package com.mueve.app.conductor.shared.domain.revision;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MotivoDeRechazoVOTest {

    @Test
    void elDetalleEsOpcionalSalvoParaOtraCausa() {
        assertThat(MotivoDeRechazoVO.of(CausaDeRechazo.ILEGIBLE, "  ").getDetalle()).isEmpty();
        assertThat(MotivoDeRechazoVO.of(CausaDeRechazo.OTRA, " Falta el  dorso ").getDetalle()).contains("Falta el dorso");
        assertThatThrownBy(() -> MotivoDeRechazoVO.por(CausaDeRechazo.OTRA))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("detalleDeRechazo");
        assertThatThrownBy(() -> MotivoDeRechazoVO.por(null)).isInstanceOf(ValorInvalidoException.class);
    }
}
