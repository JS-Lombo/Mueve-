package com.mueve.app.shared.infrastructure.security;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PropiedadesTokenDeAccesoTest {

    @Test
    void usaValoresPorDefectoCuandoNoSeConfiguran() {
        PropiedadesTokenDeAcceso propiedades = new PropiedadesTokenDeAcceso(null, " ", null, null, "", null);

        assertThat(propiedades.emisor()).isEqualTo("mueve");
        assertThat(propiedades.audiencia()).isEqualTo("mueve-api");
        assertThat(propiedades.duracion()).isEqualTo(Duration.ofMinutes(15));
        assertThat(propiedades.idClave()).isEqualTo("mueve-1");
        assertThat(propiedades.tieneClavesConfiguradas()).isFalse();
    }

    @Test
    void exigeLasDosClavesJuntas() {
        assertThatThrownBy(() -> new PropiedadesTokenDeAcceso(null, null, null, null, "privada", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PropiedadesTokenDeAcceso(null, null, null, null, null, "publica"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(new PropiedadesTokenDeAcceso(null, null, null, null, "privada", "publica").tieneClavesConfiguradas())
                .isTrue();
    }

    @Test
    void rechazaUnaDuracionQueNoSeaPositiva() {
        assertThatThrownBy(() -> new PropiedadesTokenDeAcceso(null, null, Duration.ZERO, null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PropiedadesTokenDeAcceso(null, null, Duration.ofMinutes(-1), null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
