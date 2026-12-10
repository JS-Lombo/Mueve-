package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.evento.ConductorRegistrado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.EstadoDeConductorCambiado;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.TransicionDeEstadoDeConductorInvalidaException;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConduccionVO;
import com.mueve.app.conductor.shared.domain.vo.MotivoSuspensionVO;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.modelo.RaizDeAgregado;

import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.HABILITADO;
import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.PENDIENTE_VERIFICACION;
import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.SUSPENDIDO;
import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Rol de conductor de una persona ({@link UsuarioId}): su licencia y su habilitación para hacer envíos.
 *
 * <p>Relación uno a uno con el usuario (restricción única en {@code usuario_id}) y con su vehículo
 * (el agregado {@code Vehiculo} referencia a este conductor por {@link ConductorId}).
 *
 * <p>Invariante: tiene motivo de suspensión si y solo si está {@link EstadoConductor#SUSPENDIDO}.
 */
public final class Conductor extends RaizDeAgregado {

    private final ConductorId id;
    private final UsuarioId usuarioId;
    private LicenciaConduccionVO licencia;
    private EstadoConductor estado;
    private MotivoSuspensionVO motivoSuspension;

    private Conductor(ConductorId id, Long version, UsuarioId usuarioId, LicenciaConduccionVO licencia,
                      EstadoConductor estado, MotivoSuspensionVO motivoSuspension) {
        super(version);
        this.id = requerido("id", id);
        this.usuarioId = requerido("usuarioId", usuarioId);
        this.licencia = requerido("licencia", licencia);
        this.estado = requerido("estado", estado);
        if ((estado == SUSPENDIDO) != (motivoSuspension != null)) {
            throw new ValorInvalidoException("motivoSuspension", "es obligatorio solo cuando el estado es SUSPENDIDO");
        }
        this.motivoSuspension = motivoSuspension;
    }

    /**
     * Registra a una persona como conductor; queda {@link EstadoConductor#PENDIENTE_VERIFICACION}.
     */
    public static Conductor registrar(ConductorId id, UsuarioId usuarioId, LicenciaConduccionVO licencia) {
        Conductor conductor = new Conductor(id, null, usuarioId, licencia, PENDIENTE_VERIFICACION, null);
        conductor.registrarEvento(new ConductorRegistrado(id.valor(), usuarioId.valor(), Instant.now()));
        return conductor;
    }

    /**
     * Reconstruye un conductor existente (desde persistencia). No genera eventos.
     */
    public static Conductor reconstituir(ConductorId id, Long version, UsuarioId usuarioId,
                                         LicenciaConduccionVO licencia, EstadoConductor estado,
                                         MotivoSuspensionVO motivoSuspension) {
        return new Conductor(id, requerido("version", version), usuarioId, licencia, estado, motivoSuspension);
    }

    /** Verificados sus documentos, puede empezar a hacer envíos. */
    public void aprobar() {
        cambiarEstado("aprobar", HABILITADO, null, EnumSet.of(PENDIENTE_VERIFICACION));
    }

    public void suspender(MotivoSuspensionVO motivo) {
        requerido("motivoSuspension", motivo);
        cambiarEstado("suspender", SUSPENDIDO, motivo, EnumSet.of(HABILITADO));
    }

    public void rehabilitar() {
        cambiarEstado("rehabilitar", HABILITADO, null, EnumSet.of(SUSPENDIDO));
    }

    /** Reemplaza la licencia por una que vence después de la actual. */
    public void renovarLicencia(LicenciaConduccionVO nuevaLicencia) {
        requerido("licencia", nuevaLicencia);
        if (!nuevaLicencia.getFechaVencimiento().isAfter(licencia.getFechaVencimiento())) {
            throw new RenovacionDeDocumentoInvalidaException("la licencia de conducción");
        }
        this.licencia = nuevaLicencia;
    }

    /** Si su licencia le permite conducir ese tipo de vehículo. */
    public boolean puedeConducir(TipoVehiculo tipoVehiculo) {
        return licencia.habilitaPara(requerido("tipoVehiculo", tipoVehiculo));
    }

    /** Habilitado y con la licencia vigente ese día. */
    public boolean puedeRealizarEnviosEn(LocalDate fecha) {
        return estado == HABILITADO && licencia.estaVigenteEn(fecha);
    }

    private void cambiarEstado(String accion, EstadoConductor nuevoEstado, MotivoSuspensionVO motivo,
                               Set<EstadoConductor> estadosDeOrigenPermitidos) {
        if (!estadosDeOrigenPermitidos.contains(estado)) {
            throw new TransicionDeEstadoDeConductorInvalidaException(accion, estado);
        }
        EstadoConductor anterior = estado;
        this.estado = nuevoEstado;
        this.motivoSuspension = motivo;
        registrarEvento(new EstadoDeConductorCambiado(id.valor(), anterior, nuevoEstado,
                motivo == null ? null : motivo.getValor(), Instant.now()));
    }

    public ConductorId getId() {
        return id;
    }

    public UsuarioId getUsuarioId() {
        return usuarioId;
    }

    public LicenciaConduccionVO getLicencia() {
        return licencia;
    }

    public EstadoConductor getEstado() {
        return estado;
    }

    public Optional<MotivoSuspensionVO> getMotivoSuspension() {
        return Optional.ofNullable(motivoSuspension);
    }
}
