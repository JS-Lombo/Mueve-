package com.mueve.app.shared.domain.acceso;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccesoDeUsuarioTest {

    @Test
    void puedeSoloSiTieneElPermisoYSuCuentaPuedeOperar() {
        UsuarioId usuarioId = UsuarioId.nuevo();

        assertThat(new AccesoDeUsuario(usuarioId, true, Set.of("ENVIO_CREAR")).puede("ENVIO_CREAR")).isTrue();
        assertThat(new AccesoDeUsuario(usuarioId, true, Set.of("ENVIO_CREAR")).puede("PAGO_REEMBOLSAR")).isFalse();
        assertThat(new AccesoDeUsuario(usuarioId, false, Set.of("ENVIO_CREAR")).puede("ENVIO_CREAR")).isFalse();
    }

    @Test
    void losPermisosNoSePuedenModificarDesdeFuera() {
        Set<String> permisos = new HashSet<>(Set.of("ENVIO_CREAR"));
        AccesoDeUsuario acceso = new AccesoDeUsuario(UsuarioId.nuevo(), true, permisos);

        permisos.add("PAGO_REEMBOLSAR");

        assertThat(acceso.permisos()).containsExactly("ENVIO_CREAR");
        assertThatThrownBy(() -> acceso.permisos().add("PAGO_REEMBOLSAR"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void exigePersonaYPermisos() {
        assertThatThrownBy(() -> new AccesoDeUsuario(null, true, Set.of())).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> new AccesoDeUsuario(UsuarioId.nuevo(), true, null))
                .isInstanceOf(ValorInvalidoException.class);
    }
}
