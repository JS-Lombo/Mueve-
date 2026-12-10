package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Correo electrónico de una persona. Se guarda en minúsculas para que la unicidad no dependa de mayúsculas.
 */
@EqualsAndHashCode
public final class CorreoElectronicoVO {

    public static final int MAX = 254;
    private static final String CAMPO = "correoElectronico";
    private static final Pattern PATRON =
            Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)*\\.[a-z]{2,}$");

    private final String valor;

    private CorreoElectronicoVO(String raw) {
        String v = Valores.texto(CAMPO, raw, 3, MAX).toLowerCase(Locale.ROOT);
        if (!PATRON.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO, "no tiene un formato válido");
        }
        this.valor = v;
    }

    public static CorreoElectronicoVO of(String raw) {
        return new CorreoElectronicoVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
