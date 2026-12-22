package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoExcepcionDePermisoVO;
import lombok.EqualsAndHashCode;

import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Permiso que una cuenta puntual tiene o deja de tener por fuera de sus roles, con el motivo.
 *
 * <p>Permite, por ejemplo, quitarle a un conductor el permiso de aceptar viajes sin cambiar el rol
 * {@code CONDUCTOR}, que comparten todos los demás. Objeto de valor: cambiar una excepción es reemplazarla.
 */
@EqualsAndHashCode
public final class ExcepcionDePermiso {

    private final Permiso permiso;
    private final TipoExcepcionDePermiso tipo;
    private final MotivoExcepcionDePermisoVO motivo;

    private ExcepcionDePermiso(Permiso permiso, TipoExcepcionDePermiso tipo, MotivoExcepcionDePermisoVO motivo) {
        this.permiso = requerido("permiso", permiso);
        this.tipo = requerido("tipo", tipo);
        this.motivo = requerido("motivoExcepcionDePermiso", motivo);
    }

    public static ExcepcionDePermiso of(Permiso permiso, TipoExcepcionDePermiso tipo,
                                        MotivoExcepcionDePermisoVO motivo) {
        return new ExcepcionDePermiso(permiso, tipo, motivo);
    }

    public static ExcepcionDePermiso concesion(Permiso permiso, MotivoExcepcionDePermisoVO motivo) {
        return new ExcepcionDePermiso(permiso, TipoExcepcionDePermiso.CONCEDIDO, motivo);
    }

    public static ExcepcionDePermiso revocacion(Permiso permiso, MotivoExcepcionDePermisoVO motivo) {
        return new ExcepcionDePermiso(permiso, TipoExcepcionDePermiso.REVOCADO, motivo);
    }

    public boolean concede() {
        return tipo == TipoExcepcionDePermiso.CONCEDIDO;
    }

    public boolean revoca() {
        return tipo == TipoExcepcionDePermiso.REVOCADO;
    }

    public Permiso getPermiso() {
        return permiso;
    }

    public TipoExcepcionDePermiso getTipo() {
        return tipo;
    }

    public MotivoExcepcionDePermisoVO getMotivo() {
        return motivo;
    }

    @Override
    public String toString() {
        return tipo + " " + permiso + " (" + motivo + ")";
    }
}
