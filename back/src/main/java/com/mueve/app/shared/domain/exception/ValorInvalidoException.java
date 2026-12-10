package com.mueve.app.shared.domain.exception;

/**
 * Se lanza cuando un valor no cumple las invariantes de un Value Object del dominio.
 */
public class ValorInvalidoException extends RuntimeException {

    private final String campo;

    public ValorInvalidoException(String campo, String mensaje) {
        super(campo + ": " + mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
