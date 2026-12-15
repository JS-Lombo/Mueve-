package com.mueve.app.autorizacion.shared.domain.vo;

import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

/**
 * Explicación para las personas administradoras de para qué sirve un rol.
 */
@EqualsAndHashCode
public final class DescripcionRolVO {

    public static final int MIN = 5;
    public static final int MAX = 255;

    private final String valor;

    private DescripcionRolVO(String raw) {
        this.valor = Valores.texto("descripcionRol", raw, MIN, MAX);
    }

    public static DescripcionRolVO of(String raw) {
        return new DescripcionRolVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
