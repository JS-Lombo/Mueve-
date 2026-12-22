package com.mueve.app.autorizacion.shared.domain.vo;

import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

/**
 * Razón por la que a una cuenta puntual se le concede o se le revoca un permiso, por fuera de sus roles
 * (por ejemplo, "Tres cancelaciones de viaje seguidas"). Queda como trazabilidad para soporte y auditoría.
 */
@EqualsAndHashCode
public final class MotivoExcepcionDePermisoVO {

    public static final int MIN = 5;
    public static final int MAX = 255;

    private final String valor;

    private MotivoExcepcionDePermisoVO(String raw) {
        this.valor = Valores.texto("motivoExcepcionDePermiso", raw, MIN, MAX);
    }

    public static MotivoExcepcionDePermisoVO of(String raw) {
        return new MotivoExcepcionDePermisoVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
