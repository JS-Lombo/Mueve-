package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.configuracion;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class PropiedadesSesionTest {

    @Test
    void duraTreintaDiasSiNoSeConfigura() {
        assertThat(new PropiedadesSesion(null).duracion()).isEqualTo(Duration.ofDays(30));
        assertThat(new ConfiguracionDeSesion().politicaDeSesion(new PropiedadesSesion(Duration.ofDays(7))).duracion())
                .isEqualTo(Duration.ofDays(7));
    }
}
