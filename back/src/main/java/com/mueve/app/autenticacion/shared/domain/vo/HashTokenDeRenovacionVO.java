package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.util.regex.Pattern;

/**
 * Huella SHA-256 (64 caracteres hexadecimales) del secreto de un refresh token. Es lo único que se guarda:
 * quien lea la base de datos no puede usar las sesiones.
 */
@EqualsAndHashCode
public final class HashTokenDeRenovacionVO {

    private static final Pattern FORMATO = Pattern.compile("^[0-9a-f]{64}$");

    private final String valor;

    private HashTokenDeRenovacionVO(String raw) {
        if (raw == null || !FORMATO.matcher(raw).matches()) {
            throw new ValorInvalidoException("hashTokenDeRenovacion", "debe ser un SHA-256 en hexadecimal");
        }
        this.valor = raw;
    }

    public static HashTokenDeRenovacionVO of(String raw) {
        return new HashTokenDeRenovacionVO(raw);
    }

    public String getValor() {
        return valor;
    }

    /** No se muestra completo en logs ni mensajes. */
    @Override
    public String toString() {
        return valor.substring(0, 8) + "…";
    }
}
