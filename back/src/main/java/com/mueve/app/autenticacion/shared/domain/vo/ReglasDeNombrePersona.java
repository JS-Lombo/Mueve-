package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;

import java.util.regex.Pattern;

/**
 * Reglas comunes a nombres y apellidos de personas (evita duplicarlas en cada Value Object).
 */
final class ReglasDeNombrePersona {

    static final int MIN = 2;
    static final int MAX = 50;

    private static final Pattern PATRON = Pattern.compile("^[\\p{L}][\\p{L}\\s'.-]*$");

    private ReglasDeNombrePersona() {
    }

    static String validar(String campo, String raw) {
        String valor = Valores.texto(campo, raw, MIN, MAX);
        if (!PATRON.matcher(valor).matches()) {
            throw new ValorInvalidoException(campo, "solo admite letras, espacios, apóstrofes, puntos y guiones");
        }
        return valor;
    }
}
