package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

/**
 * Razón por la que se suspende a un conductor (queda como trazabilidad).
 */
@EqualsAndHashCode
public final class MotivoSuspensionVO {

    public static final int MIN = 5;
    public static final int MAX = 255;

    private final String valor;

    private MotivoSuspensionVO(String raw) {
        this.valor = Valores.texto("motivoSuspension", raw, MIN, MAX);
    }

    public static MotivoSuspensionVO of(String raw) {
        return new MotivoSuspensionVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
