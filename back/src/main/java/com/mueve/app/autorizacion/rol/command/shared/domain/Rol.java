package com.mueve.app.autorizacion.rol.command.shared.domain;

import com.mueve.app.autorizacion.rol.command.shared.domain.evento.PermisoAgregadoARol;
import com.mueve.app.autorizacion.rol.command.shared.domain.evento.PermisoQuitadoDeRol;
import com.mueve.app.autorizacion.rol.command.shared.domain.evento.RolCreado;
import com.mueve.app.autorizacion.rol.command.shared.domain.exception.RolSinPermisosException;
import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.DescripcionRolVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.modelo.RaizDeAgregado;

import java.time.Instant;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Conjunto con nombre de {@link Permiso}s que se asigna a las cuentas de la aplicación.
 *
 * <p>Invariantes:
 * <ul>
 *   <li>El nombre es único (lo garantiza la base de datos y el caso de uso que crea el rol) y no cambia.</li>
 *   <li>Un rol siempre tiene al menos un permiso: no se puede quitar el último.</li>
 * </ul>
 *
 * <p>Agregar un permiso que ya tiene o quitar uno que no tiene no cambia nada ni emite eventos.
 */
public final class Rol extends RaizDeAgregado {

    private final RolId id;
    private final NombreRolVO nombre;
    private DescripcionRolVO descripcion;
    private final EnumSet<Permiso> permisos;

    private Rol(RolId id, Long version, NombreRolVO nombre, DescripcionRolVO descripcion,
                Collection<Permiso> permisos) {
        super(version);
        this.id = requerido("id", id);
        this.nombre = requerido("nombre", nombre);
        this.descripcion = requerido("descripcion", descripcion);
        requerido("permisos", permisos);
        if (permisos.isEmpty()) {
            throw new ValorInvalidoException("permisos", "un rol debe tener al menos un permiso");
        }
        if (permisos.stream().anyMatch(Objects::isNull)) {
            throw new ValorInvalidoException("permisos", "no puede contener valores vacíos");
        }
        this.permisos = EnumSet.copyOf(permisos);
    }

    /**
     * Crea un rol nuevo con sus permisos iniciales (al menos uno).
     */
    public static Rol crear(RolId id, NombreRolVO nombre, DescripcionRolVO descripcion,
                            Collection<Permiso> permisos) {
        Rol rol = new Rol(id, null, nombre, descripcion, permisos);
        rol.registrarEvento(new RolCreado(id.valor(), nombre.getValor(), Set.copyOf(rol.permisos), Instant.now()));
        return rol;
    }

    /**
     * Reconstruye un rol existente (desde persistencia). No genera eventos.
     */
    public static Rol reconstituir(RolId id, Long version, NombreRolVO nombre, DescripcionRolVO descripcion,
                                   Collection<Permiso> permisos) {
        return new Rol(id, requerido("version", version), nombre, descripcion, permisos);
    }

    public void agregarPermiso(Permiso permiso) {
        requerido("permiso", permiso);
        if (permisos.add(permiso)) {
            registrarEvento(new PermisoAgregadoARol(id.valor(), permiso, Instant.now()));
        }
    }

    public void quitarPermiso(Permiso permiso) {
        requerido("permiso", permiso);
        if (!permisos.contains(permiso)) {
            return;
        }
        if (permisos.size() == 1) {
            throw new RolSinPermisosException(nombre);
        }
        permisos.remove(permiso);
        registrarEvento(new PermisoQuitadoDeRol(id.valor(), permiso, Instant.now()));
    }

    public void cambiarDescripcion(DescripcionRolVO nuevaDescripcion) {
        this.descripcion = requerido("descripcion", nuevaDescripcion);
    }

    public boolean tienePermiso(Permiso permiso) {
        return permisos.contains(permiso);
    }

    public RolId getId() {
        return id;
    }

    public NombreRolVO getNombre() {
        return nombre;
    }

    public DescripcionRolVO getDescripcion() {
        return descripcion;
    }

    /** Copia inmutable: los permisos solo cambian con {@link #agregarPermiso} y {@link #quitarPermiso}. */
    public Set<Permiso> getPermisos() {
        return Set.copyOf(permisos);
    }
}
