package com.mueve.app.autorizacion.shared.domain.vo;

import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

/**
 * Razón por la que se bloquea el acceso de un usuario a la aplicación (queda como trazabilidad).
 */
@EqualsAndHashCode
public final class MotivoBloqueoVO {

    public static final int MIN = 5;
    public static final int MAX = 255;

    private final String valor;

    private MotivoBloqueoVO(String raw) {
        this.valor = Valores.texto("motivoBloqueo", raw, MIN, MAX);
    }

    public static MotivoBloqueoVO of(String raw) {
        return new MotivoBloqueoVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
