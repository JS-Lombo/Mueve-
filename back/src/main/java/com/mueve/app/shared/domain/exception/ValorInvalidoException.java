package com.mueve.app.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;

/**
 * Se lanza cuando un valor no cumple las invariantes de un Value Object del dominio.
 * Código {@link CodigoError#VALOR_INVALIDO}; indica además qué campo falló.
 */
public class ValorInvalidoException extends DomainException {

    private final String campo;

    public ValorInvalidoException(String campo, String mensaje) {
        super(CodigoError.VALOR_INVALIDO, campo + ": " + mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
