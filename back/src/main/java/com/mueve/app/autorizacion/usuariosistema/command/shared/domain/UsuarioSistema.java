package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.EstadoDeUsuarioSistemaCambiado;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.UsuarioSistemaCreado;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception.TransicionDeEstadoInvalidaException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.modelo.RaizDeAgregado;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.ACTIVO;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.BLOQUEADO;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.DESACTIVADO;
import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Cuenta de una persona ({@link UsuarioId}) dentro de la aplicación: controla si puede operar
 * y, más adelante, qué roles y permisos tiene.
 *
 * <p>Relación uno a uno con el usuario: cada {@code UsuarioId} tiene como máximo un {@code UsuarioSistema}
 * (lo garantiza una restricción única en base de datos y el caso de uso que la crea).
 *
 * <p>Invariante: tiene motivo de bloqueo si y solo si está {@link EstadoUsuarioSistema#BLOQUEADO}.
 */
public final class UsuarioSistema extends RaizDeAgregado {

    private final UsuarioSistemaId id;
    private final UsuarioId usuarioId;
    private EstadoUsuarioSistema estado;
    private MotivoBloqueoVO motivoBloqueo;

    private UsuarioSistema(UsuarioSistemaId id, Long version, UsuarioId usuarioId,
                           EstadoUsuarioSistema estado, MotivoBloqueoVO motivoBloqueo) {
        super(version);
        this.id = requerido("id", id);
        this.usuarioId = requerido("usuarioId", usuarioId);
        this.estado = requerido("estado", estado);
        if ((estado == BLOQUEADO) != (motivoBloqueo != null)) {
            throw new ValorInvalidoException("motivoBloqueo", "es obligatorio solo cuando el estado es BLOQUEADO");
        }
        this.motivoBloqueo = motivoBloqueo;
    }

    /**
     * Crea la cuenta de una persona en la aplicación; nace {@link EstadoUsuarioSistema#ACTIVO}.
     */
    public static UsuarioSistema crearPara(UsuarioSistemaId id, UsuarioId usuarioId) {
        UsuarioSistema usuarioSistema = new UsuarioSistema(id, null, usuarioId, ACTIVO, null);
        usuarioSistema.registrarEvento(new UsuarioSistemaCreado(id.valor(), usuarioId.valor(), Instant.now()));
        return usuarioSistema;
    }

    /**
     * Reconstruye una cuenta existente (desde persistencia). No genera eventos.
     */
    public static UsuarioSistema reconstituir(UsuarioSistemaId id, Long version, UsuarioId usuarioId,
                                              EstadoUsuarioSistema estado, MotivoBloqueoVO motivoBloqueo) {
        return new UsuarioSistema(id, requerido("version", version), usuarioId, estado, motivoBloqueo);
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
}
