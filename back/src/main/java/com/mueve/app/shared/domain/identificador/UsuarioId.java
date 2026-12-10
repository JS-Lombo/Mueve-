package com.mueve.app.shared.domain.identificador;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;

import java.util.UUID;

/**
 * Identidad de una persona usuaria de Mueve.
 *
 * <p>Vive en el shared kernel porque otros bounded contexts (autorizacion, cliente, conductor)
 * referencian al usuario <b>solo por su identidad</b>, nunca por el objeto completo.
 */
public record UsuarioId(UUID valor) {

    public UsuarioId {
        if (valor == null) {
            throw new ValorInvalidoException("usuarioId", "es obligatorio");
        }
    }

    public static UsuarioId nuevo() {
        return new UsuarioId(UUID.randomUUID());
    }

    public static UsuarioId of(UUID valor) {
        return new UsuarioId(valor);
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
