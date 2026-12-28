package com.mueve.app.conductor.shared.infrastructure.almacenamiento;

import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PropiedadesAlmacenTest {

    @Test
    void sinEndpointNiClavesUsaAwsConLasCredencialesDelEntorno() {
        PropiedadesAlmacen aws = new PropiedadesAlmacen(URI.create(""), "sa-east-1", "mueve", "", "");

        assertThat(aws.tieneEndpoint()).isFalse();
        assertThat(aws.tieneCredenciales()).isFalse();
    }

    @Test
    void lasClavesVanJuntasYLaSecretaNoSeMuestra() {
        assertThatThrownBy(() -> new PropiedadesAlmacen(null, "sa-east-1", "mueve", "clave", ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PropiedadesAlmacen(null, "sa-east-1", " ", "", ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(new PropiedadesAlmacen(null, "sa-east-1", "mueve", "clave", "super-secreta").toString())
                .doesNotContain("super-secreta");
    }
}
