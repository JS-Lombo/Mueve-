package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoExcepcionDePermisoVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.EstadoDeUsuarioSistemaCambiado;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.PermisoConcedidoAUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.PermisoRestablecidoEnUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.PermisoRevocadoAUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.RolAsignadoAUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.RolRetiradoDeUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.UsuarioSistemaCreado;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception.TransicionDeEstadoInvalidaException;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception.UsuarioSistemaSinRolesException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.modelo.RaizDeAgregado;

import java.time.Instant;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.ACTIVO;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.BLOQUEADO;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.DESACTIVADO;
import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Cuenta de una persona ({@link UsuarioId}) dentro de la aplicación: controla si puede operar,
 * qué roles tiene y qué permisos tiene o deja de tener por fuera de ellos.
 *
 * <p>Sus permisos efectivos son los de sus roles, más los que se le concedieron, menos los que se le
 * revocaron ({@link ExcepcionDePermiso}). Así, un cambio en un rol llega a todas las cuentas que lo tienen,
 * y a una cuenta puntual se le puede quitar o dar un permiso sin tocar el rol.
 *
 * <p>Relación uno a uno con el usuario: cada {@code UsuarioId} tiene como máximo un {@code UsuarioSistema}
 * (lo garantiza una restricción única en base de datos y el caso de uso que la crea).
 *
 * <p>Invariantes:
 * <ul>
 *   <li>Tiene motivo de bloqueo si y solo si está {@link EstadoUsuarioSistema#BLOQUEADO}.</li>
 *   <li>Tiene siempre al menos un rol: no se puede retirar el último.</li>
 *   <li>Tiene como máximo una excepción por permiso, siempre con motivo.</li>
 * </ul>
 *
 * <p>Los roles se referencian solo por {@link RolId}; para saber sus permisos hay que cargarlos
 * ({@link #permisos(Collection)}, {@link #puede(Permiso, Collection)}).
 */
public final class UsuarioSistema extends RaizDeAgregado {

    private final UsuarioSistemaId id;
    private final UsuarioId usuarioId;
    private EstadoUsuarioSistema estado;
    private MotivoBloqueoVO motivoBloqueo;
    private final Set<RolId> roles;
    private final Map<Permiso, ExcepcionDePermiso> excepcionesDePermiso;

    private UsuarioSistema(UsuarioSistemaId id, Long version, UsuarioId usuarioId,
                           EstadoUsuarioSistema estado, MotivoBloqueoVO motivoBloqueo, Collection<RolId> roles,
                           Collection<ExcepcionDePermiso> excepcionesDePermiso) {
        super(version);
        this.id = requerido("id", id);
        this.usuarioId = requerido("usuarioId", usuarioId);
        this.estado = requerido("estado", estado);
        if ((estado == BLOQUEADO) != (motivoBloqueo != null)) {
            throw new ValorInvalidoException("motivoBloqueo", "es obligatorio solo cuando el estado es BLOQUEADO");
        }
        this.motivoBloqueo = motivoBloqueo;
        requerido("roles", roles);
        if (roles.isEmpty()) {
            throw new ValorInvalidoException("roles", "una cuenta debe tener al menos un rol");
        }
        if (roles.stream().anyMatch(Objects::isNull)) {
            throw new ValorInvalidoException("roles", "no puede contener valores vacíos");
        }
        this.roles = new HashSet<>(roles);
        requerido("excepcionesDePermiso", excepcionesDePermiso);
        this.excepcionesDePermiso = new EnumMap<>(Permiso.class);
        for (ExcepcionDePermiso excepcion : excepcionesDePermiso) {
            if (excepcion == null) {
                throw new ValorInvalidoException("excepcionesDePermiso", "no puede contener valores vacíos");
            }
            if (this.excepcionesDePermiso.putIfAbsent(excepcion.getPermiso(), excepcion) != null) {
                throw new ValorInvalidoException("excepcionesDePermiso",
                        "tiene más de una excepción para el permiso " + excepcion.getPermiso());
            }
        }
    }

    /**
     * Crea la cuenta de una persona en la aplicación con sus roles iniciales (al menos uno);
     * nace {@link EstadoUsuarioSistema#ACTIVO}.
     */
    public static UsuarioSistema crearPara(UsuarioSistemaId id, UsuarioId usuarioId, Collection<RolId> rolesIniciales) {
        UsuarioSistema usuarioSistema = new UsuarioSistema(id, null, usuarioId, ACTIVO, null, rolesIniciales, Set.of());
        usuarioSistema.registrarEvento(new UsuarioSistemaCreado(id.valor(), usuarioId.valor(),
                usuarioSistema.roles.stream().map(RolId::valor).collect(Collectors.toUnmodifiableSet()), Instant.now()));
        return usuarioSistema;
    }

    /**
     * Reconstruye una cuenta existente (desde persistencia). No genera eventos.
     */
    public static UsuarioSistema reconstituir(UsuarioSistemaId id, Long version, UsuarioId usuarioId,
                                              EstadoUsuarioSistema estado, MotivoBloqueoVO motivoBloqueo,
                                              Collection<RolId> roles,
                                              Collection<ExcepcionDePermiso> excepcionesDePermiso) {
        return new UsuarioSistema(id, requerido("version", version), usuarioId, estado, motivoBloqueo, roles,
                excepcionesDePermiso);
    }

    /** Da un rol a la cuenta. Si ya lo tenía no cambia nada ni emite eventos. */
    public void asignarRol(RolId rolId) {
        requerido("rolId", rolId);
        if (roles.add(rolId)) {
            registrarEvento(new RolAsignadoAUsuarioSistema(id.valor(), rolId.valor(), Instant.now()));
        }
    }

    /** Retira un rol de la cuenta. Si no lo tenía no cambia nada; no se puede retirar el último. */
    public void retirarRol(RolId rolId) {
        requerido("rolId", rolId);
        if (!roles.contains(rolId)) {
            return;
        }
        if (roles.size() == 1) {
            throw new UsuarioSistemaSinRolesException(id);
        }
        roles.remove(rolId);
        registrarEvento(new RolRetiradoDeUsuarioSistema(id.valor(), rolId.valor(), Instant.now()));
    }

    public boolean tieneRol(RolId rolId) {
        return roles.contains(rolId);
    }

    /**
     * Le da a la cuenta un permiso por fuera de sus roles, con su motivo. Reemplaza la revocación del
     * mismo permiso si la había. Si ya tenía esa misma concesión no cambia nada ni emite eventos.
     */
    public void concederPermiso(Permiso permiso, MotivoExcepcionDePermisoVO motivo) {
        if (registrarExcepcion(ExcepcionDePermiso.concesion(permiso, motivo))) {
            registrarEvento(new PermisoConcedidoAUsuarioSistema(id.valor(), permiso, motivo.getValor(), Instant.now()));
        }
    }

    /**
     * Le quita a la cuenta un permiso aunque sus roles se lo den, con su motivo (por ejemplo, que un conductor
     * deje de aceptar viajes). Reemplaza la concesión del mismo permiso si la había. Si ya tenía esa misma
     * revocación no cambia nada ni emite eventos.
     */
    public void revocarPermiso(Permiso permiso, MotivoExcepcionDePermisoVO motivo) {
        if (registrarExcepcion(ExcepcionDePermiso.revocacion(permiso, motivo))) {
            registrarEvento(new PermisoRevocadoAUsuarioSistema(id.valor(), permiso, motivo.getValor(), Instant.now()));
        }
    }

    /**
     * Quita la excepción de un permiso: la cuenta vuelve a tenerlo solo si sus roles se lo dan.
     * Si no había excepción no cambia nada.
     */
    public void restablecerPermiso(Permiso permiso) {
        requerido("permiso", permiso);
        if (excepcionesDePermiso.remove(permiso) != null) {
            registrarEvento(new PermisoRestablecidoEnUsuarioSistema(id.valor(), permiso, Instant.now()));
        }
    }

    private boolean registrarExcepcion(ExcepcionDePermiso excepcion) {
        return !excepcion.equals(excepcionesDePermiso.put(excepcion.getPermiso(), excepcion));
    }

    /** Excepción vigente para un permiso, si la hay. */
    public Optional<ExcepcionDePermiso> excepcionDe(Permiso permiso) {
        requerido("permiso", permiso);
        return Optional.ofNullable(excepcionesDePermiso.get(permiso));
    }

    /**
     * Permisos efectivos de la cuenta: los de sus roles (a partir de los roles cargados), más los concedidos,
     * menos los revocados. Los roles cargados que la cuenta no tiene se ignoran, así que pasar roles de más
     * no concede permisos.
     */
    public Set<Permiso> permisos(Collection<Rol> rolesCargados) {
        requerido("rolesCargados", rolesCargados);
        EnumSet<Permiso> permisos = EnumSet.noneOf(Permiso.class);
        rolesCargados.stream()
                .filter(rol -> roles.contains(rol.getId()))
                .forEach(rol -> permisos.addAll(rol.getPermisos()));
        excepcionesDePermiso.values().forEach(excepcion -> {
            if (excepcion.concede()) {
                permisos.add(excepcion.getPermiso());
            } else {
                permisos.remove(excepcion.getPermiso());
            }
        });
        return Set.copyOf(permisos);
    }

    /**
     * Indica si la cuenta puede realizar una acción: debe poder operar (estar ACTIVA) y tener el permiso
     * entre sus permisos efectivos ({@link #permisos(Collection)}).
     */
    public boolean puede(Permiso permiso, Collection<Rol> rolesCargados) {
        requerido("permiso", permiso);
        return puedeOperar() && permisos(rolesCargados).contains(permiso);
    }

    /** La persona deja de usar la aplicación por decisión propia o administrativa. Requiere estar ACTIVO. */
    public void desactivar() {
        cambiarEstado("desactivar", DESACTIVADO, null, EnumSet.of(ACTIVO));
    }

    /** Vuelve a habilitar una cuenta desactivada. No sirve para cuentas bloqueadas. */
    public void reactivar() {
        cambiarEstado("reactivar", ACTIVO, null, EnumSet.of(DESACTIVADO));
    }

    /** Retira el acceso por un motivo (fraude, incumplimiento, etc.). */
    public void bloquear(MotivoBloqueoVO motivo) {
        requerido("motivoBloqueo", motivo);
        cambiarEstado("bloquear", BLOQUEADO, motivo, EnumSet.of(ACTIVO, DESACTIVADO));
    }

    /** Levanta un bloqueo; la cuenta vuelve a quedar ACTIVA. */
    public void desbloquear() {
        cambiarEstado("desbloquear", ACTIVO, null, EnumSet.of(BLOQUEADO));
    }

    public boolean puedeOperar() {
        return estado.permiteOperar();
    }

    private void cambiarEstado(String accion, EstadoUsuarioSistema nuevoEstado, MotivoBloqueoVO motivo,
                               Set<EstadoUsuarioSistema> estadosDeOrigenPermitidos) {
        if (!estadosDeOrigenPermitidos.contains(estado)) {
            throw new TransicionDeEstadoInvalidaException(accion, estado);
        }
        EstadoUsuarioSistema anterior = estado;
        this.estado = nuevoEstado;
        this.motivoBloqueo = motivo;
        registrarEvento(new EstadoDeUsuarioSistemaCambiado(id.valor(), usuarioId.valor(), anterior, nuevoEstado,
                motivo == null ? null : motivo.getValor(), Instant.now()));
    }

    public UsuarioSistemaId getId() {
        return id;
    }

    public UsuarioId getUsuarioId() {
        return usuarioId;
    }

    public EstadoUsuarioSistema getEstado() {
        return estado;
    }

    public Optional<MotivoBloqueoVO> getMotivoBloqueo() {
        return Optional.ofNullable(motivoBloqueo);
    }

    /** Copia inmutable: los roles solo cambian con {@link #asignarRol} y {@link #retirarRol}. */
    public Set<RolId> getRoles() {
        return Set.copyOf(roles);
    }

    /**
     * Copia inmutable: las excepciones solo cambian con {@link #concederPermiso}, {@link #revocarPermiso}
     * y {@link #restablecerPermiso}.
     */
    public Set<ExcepcionDePermiso> getExcepcionesDePermiso() {
        return Set.copyOf(excepcionesDePermiso.values());
    }
}
