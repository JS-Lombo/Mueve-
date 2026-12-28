package com.mueve.app.conductor.shared.domain.revision;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RevisorTest {

    private static final UsuarioId PERSONA = UsuarioId.nuevo();

    @Test
    void unaPersonaSeReconocePorSuId() {
        Revisor revisor = Revisor.persona(PERSONA);

        assertThat(revisor.es(PERSONA)).isTrue();
        assertThat(revisor.es(UsuarioId.nuevo())).isFalse();
        assertThat(revisor.getPersona()).contains(PERSONA);
        assertThat(revisor.getVerificador()).isEmpty();
    }

    @Test
    void elSistemaNoEsNingunaPersona() {
        Revisor revisor = Revisor.sistema("RENAPER");

        assertThat(revisor.es(PERSONA)).isFalse();
        assertThat(revisor.getPersona()).isEmpty();
        assertThat(revisor.getVerificador()).contains("RENAPER");
    }

    @Test
    void siempreEsUnoDeLosDos() {
        assertThatThrownBy(() -> Revisor.reconstituir(null, null)).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> Revisor.reconstituir(PERSONA, "RENAPER")).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> Revisor.persona(null)).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> Revisor.sistema(" ")).isInstanceOf(ValorInvalidoException.class);
    }
}
