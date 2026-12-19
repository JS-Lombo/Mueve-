package com.mueve.app.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.ComunErrorCode;
import com.mueve.app.shared.domain.errorcode.ErrorCodeDePrueba;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainExceptionTest {

    @Test
    void sinMensajeUsaLaDescripcionDelCodigo() {
        DomainException excepcion = new DomainException(ErrorCodeDePrueba.RECURSO_DE_PRUEBA_NO_ENCONTRADO);

        assertThat(excepcion.getCodigo()).isEqualTo(ErrorCodeDePrueba.RECURSO_DE_PRUEBA_NO_ENCONTRADO);
        assertThat(excepcion).hasMessage("El recurso de prueba no existe");
    }

    @Test
    void conMensajeConservaElDetalle() {
        DomainException excepcion = new DomainException(ErrorCodeDePrueba.RECURSO_DE_PRUEBA_NO_ENCONTRADO, "No existe el recurso 42");

        assertThat(excepcion).hasMessage("No existe el recurso 42");
    }

    @Test
    void elCodigoEsObligatorio() {
        assertThatThrownBy(() -> new DomainException(null, "mensaje")).isInstanceOf(NullPointerException.class);
    }

    @Test
    void unValorInvalidoLlevaSuCodigoYElCampo() {
        ValorInvalidoException excepcion = new ValorInvalidoException("telefono", "es obligatorio");

        assertThat(excepcion.getCodigo()).isEqualTo(ComunErrorCode.VALOR_INVALIDO);
        assertThat(excepcion.getCampo()).isEqualTo("telefono");
        assertThat(excepcion).hasMessage("telefono: es obligatorio");
    }
}
