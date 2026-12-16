package com.mueve.app.autenticacion.shared.infrastructure.google;

import com.mueve.app.autenticacion.shared.domain.exception.TokenGoogleInvalidoException;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprueba el cableado en el contexto de Spring: el puerto lo implementa el adaptador de Google y toma
 * los IDs de cliente de la configuración. La validación del token la cubre la prueba unitaria.
 */
@TestPropertySource(properties = "mueve.autenticacion.google.client-ids=app-android.apps.googleusercontent.com, app-ios.apps.googleusercontent.com")
class VerificadorDeCuentaGoogleAdapterIT extends PruebaIntegracion {

    @Autowired
    private VerificadorDeCuentaGoogle verificador;

    @Autowired
    private PropiedadesGoogle propiedades;

    @Test
    void elPuertoLoImplementaElAdaptadorConLaConfiguracionDeLasApps() {
        assertThat(verificador).isInstanceOf(VerificadorDeCuentaGoogleAdapter.class);
        assertThat(propiedades.clientIds())
                .containsExactly("app-android.apps.googleusercontent.com", "app-ios.apps.googleusercontent.com");
        assertThat(propiedades.jwkSetUri()).isEqualTo("https://www.googleapis.com/oauth2/v3/certs");
    }

    @Test
    void debeRechazarUnTokenMalFormadoSinConsultarAGoogle() {
        assertThatThrownBy(() -> verificador.verificar("no-es-un-jwt"))
                .isInstanceOf(TokenGoogleInvalidoException.class);
    }
}
