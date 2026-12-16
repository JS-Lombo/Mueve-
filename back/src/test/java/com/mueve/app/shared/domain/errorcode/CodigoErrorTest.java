package com.mueve.app.shared.domain.errorcode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class CodigoErrorTest {

    @ParameterizedTest
    @EnumSource(CodigoError.class)
    void cadaCodigoTieneUnEstadoHttpDeErrorYUnaDescripcion(CodigoError codigo) {
        assertThat(codigo.getEstadoHttp()).isBetween(400, 599);
        assertThat(codigo.getDescripcion()).isNotBlank();
    }

    @Test
    void usuarioNoEncontradoRespondeCon404() {
        assertThat(CodigoError.USUARIO_NO_ENCONTRADO.getEstadoHttp()).isEqualTo(404);
    }
}
