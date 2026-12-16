package com.mueve.app.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainExceptionTest {

    @Test
    void sinMensajeUsaLaDescripcionDelCodigo() {
        DomainException excepcion = new DomainException(CodigoError.USUARIO_NO_ENCONTRADO);

        assertThat(excepcion.getCodigo()).isEqualTo(CodigoError.USUARIO_NO_ENCONTRADO);
        assertThat(excepcion).hasMessage("El usuario no existe");
    }

    @Test
    void conMensajeConservaElDetalle() {
        DomainException excepcion = new DomainException(CodigoError.USUARIO_NO_ENCONTRADO, "No existe el usuario 42");

        assertThat(excepcion).hasMessage("No existe el usuario 42");
    }

    @Test
    void elCodigoEsObligatorio() {
        assertThatThrownBy(() -> new DomainException(null, "mensaje")).isInstanceOf(NullPointerException.class);
    }

    @Test
    void unValorInvalidoLlevaSuCodigoYElCampo() {
        ValorInvalidoException excepcion = new ValorInvalidoException("telefono", "es obligatorio");

        assertThat(excepcion.getCodigo()).isEqualTo(CodigoError.VALOR_INVALIDO);
        assertThat(excepcion.getCampo()).isEqualTo("telefono");
        assertThat(excepcion).hasMessage("telefono: es obligatorio");
    }
}
