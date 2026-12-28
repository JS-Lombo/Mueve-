package com.mueve.app.autenticacion.sesion.command.shared.domain;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PoliticaDeSesionTest {

    @Test
    void exigeUnaDuracionPositiva() {
        assertThat(new PoliticaDeSesion(Duration.ofDays(30)).duracion()).isEqualTo(Duration.ofDays(30));
        assertThatThrownBy(() -> new PoliticaDeSesion(null)).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> new PoliticaDeSesion(Duration.ZERO)).isInstanceOf(ValorInvalidoException.class);
    }
}
