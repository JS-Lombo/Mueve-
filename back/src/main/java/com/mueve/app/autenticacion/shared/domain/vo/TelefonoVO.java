package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.util.regex.Pattern;

/**
 * Número de teléfono (formato E.164: opcionalmente "+" y entre 7 y 15 dígitos).
 * Se ignoran espacios, guiones y paréntesis: "(+57) 300-123 4567" se guarda como "+573001234567".
 */
@EqualsAndHashCode
public final class TelefonoVO {

    public static final int MAX = 16;
    private static final String CAMPO = "telefono";
    private static final Pattern PATRON = Pattern.compile("^\\+?[0-9]{7,15}$");

    private final String valor;

    private TelefonoVO(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(CAMPO, "es obligatorio");
        }
        String v = raw.replaceAll("[\\s()\\-]", "");
        if (!PATRON.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO, "debe tener entre 7 y 15 dígitos y puede iniciar con +");
        }
        this.valor = v;
    }

    public static TelefonoVO of(String raw) {
        return new TelefonoVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
