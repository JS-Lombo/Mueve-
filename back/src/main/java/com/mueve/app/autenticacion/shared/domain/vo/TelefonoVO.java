package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Celular argentino, guardado siempre en formato internacional E.164: {@code +54 9} seguido de los 10
 * dígitos del código de área y el número (por ejemplo, {@code +5491123456789} para Buenos Aires).
 *
 * <p>Acepta el número con o sin {@code +54}, con o sin el {@code 9} y con el {@code 0} del código de área;
 * ignora espacios, guiones, puntos y paréntesis. Así, "011 2345-6789", "+54 9 11 2345 6789" y
 * "(11) 2345-6789" son el mismo teléfono. El {@code 15} del formato local no se admite: hay que escribir
 * el número con el código de área y sin el 15.
 */
@EqualsAndHashCode
public final class TelefonoVO {

    private static final String CAMPO = "telefono";
    private static final String PREFIJO_CELULAR_ARGENTINO = "+549";
    /** Prefijo opcional (+54 con o sin 9, o el 0 nacional) y 10 dígitos que empiezan con 1, 2 o 3. */
    private static final Pattern FORMATO = Pattern.compile("^(?:\\+?549?|0)?([1-3][0-9]{9})$");

    private final String valor;

    private TelefonoVO(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(CAMPO, "es obligatorio");
        }
        Matcher numero = FORMATO.matcher(raw.replaceAll("[\\s().\\-]", ""));
        if (!numero.matches()) {
            throw new ValorInvalidoException(CAMPO,
                    "debe ser un celular argentino: código de área y número, 10 dígitos en total, sin el 15");
        }
        this.valor = PREFIJO_CELULAR_ARGENTINO + numero.group(1);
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
