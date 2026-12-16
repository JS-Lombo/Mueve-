package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

/**
 * Identificador estable de una cuenta de Google (el claim {@code sub} del token). A diferencia del correo,
 * no cambia nunca: es lo que reconoce a la persona cuando vuelve a entrar con Google.
 */
@EqualsAndHashCode
public final class IdentificadorGoogleVO {

    private final String valor;

    private IdentificadorGoogleVO(String raw) {
        this.valor = Valores.texto("identificadorGoogle", raw, 1, 255);
    }

    public static IdentificadorGoogleVO of(String raw) {
        return new IdentificadorGoogleVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
