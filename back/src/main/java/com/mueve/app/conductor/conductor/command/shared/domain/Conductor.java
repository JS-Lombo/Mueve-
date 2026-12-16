package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.evento.ConductorRegistrado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.EstadoDeConductorCambiado;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorConAntecedentesException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.TransicionDeEstadoDeConductorInvalidaException;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.CuilVO;
import com.mueve.app.conductor.shared.domain.vo.DniVO;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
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
 * Rol de conductor de una persona ({@link UsuarioId}): su documentación legal en Argentina (DNI, CUIL,
 * licencia de conducir y certificado de antecedentes penales) y su habilitación para hacer envíos.
 *
 * <p>Relación uno a uno con el usuario (restricción única en {@code usuario_id}) y con su vehículo
 * (el agregado {@code Vehiculo} referencia a este conductor por {@link ConductorId}).
 *
 * <p>Invariantes:
 * <ul>
 *   <li>El CUIL contiene el DNI del conductor. DNI y CUIL no cambian.</li>
 *   <li>Tiene motivo de suspensión si y solo si está {@link EstadoConductor#SUSPENDIDO}.</li>
 *   <li>No se aprueba a un conductor cuyo certificado registra antecedentes penales.</li>
 * </ul>
 */
public final class Conductor extends RaizDeAgregado {

    private final ConductorId id;
    private final UsuarioId usuarioId;
    private final DniVO dni;
    private final CuilVO cuil;
    private LicenciaConducirVO licencia;
    private CertificadoAntecedentesVO certificadoAntecedentes;
    private EstadoConductor estado;
    private MotivoSuspensionVO motivoSuspension;

    @SuppressWarnings("java:S107") // el agregado se reconstruye con todos sus datos
    private Conductor(ConductorId id, Long version, UsuarioId usuarioId, DniVO dni, CuilVO cuil,
                      LicenciaConducirVO licencia, CertificadoAntecedentesVO certificadoAntecedentes,
                      EstadoConductor estado, MotivoSuspensionVO motivoSuspension) {
        super(version);
        this.id = requerido("id", id);
        this.usuarioId = requerido("usuarioId", usuarioId);
        this.dni = requerido("dni", dni);
        this.cuil = requerido("cuil", cuil);
        if (!cuil.correspondeA(dni)) {
            throw new ValorInvalidoException("cuil", "el CUIL " + cuil + " no corresponde al DNI " + dni);
        }
        this.licencia = requerido("licencia", licencia);
        this.certificadoAntecedentes = requerido("certificadoAntecedentes", certificadoAntecedentes);
        this.estado = requerido("estado", estado);
        if ((estado == SUSPENDIDO) != (motivoSuspension != null)) {
            throw new ValorInvalidoException("motivoSuspension", "es obligatorio solo cuando el estado es SUSPENDIDO");
        }
        this.motivoSuspension = motivoSuspension;
    }

    /**
     * Registra a una persona como conductor con su documentación; queda
     * {@link EstadoConductor#PENDIENTE_VERIFICACION} hasta que se revisen los documentos.
     */
    public static Conductor registrar(ConductorId id, UsuarioId usuarioId, DniVO dni, CuilVO cuil,
                                      LicenciaConducirVO licencia, CertificadoAntecedentesVO certificadoAntecedentes) {
        Conductor conductor = new Conductor(id, null, usuarioId, dni, cuil, licencia, certificadoAntecedentes,
                PENDIENTE_VERIFICACION, null);
        conductor.registrarEvento(new ConductorRegistrado(id.valor(), usuarioId.valor(), Instant.now()));
        return conductor;
    }

    /**
     * Reconstruye un conductor existente (desde persistencia). No genera eventos.
     */
    @SuppressWarnings("java:S107")
    public static Conductor reconstituir(ConductorId id, Long version, UsuarioId usuarioId, DniVO dni, CuilVO cuil,
                                         LicenciaConducirVO licencia, CertificadoAntecedentesVO certificadoAntecedentes,
                                         EstadoConductor estado, MotivoSuspensionVO motivoSuspension) {
        return new Conductor(id, requerido("version", version), usuarioId, dni, cuil, licencia,
                certificadoAntecedentes, estado, motivoSuspension);
    }

    /**
     * Verificados sus documentos, puede empezar a hacer envíos. No se aprueba si su certificado
     * registra antecedentes penales.
     */
    public void aprobar() {
        if (certificadoAntecedentes.registraAntecedentes()) {
            throw new ConductorConAntecedentesException(id);
        }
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
    public void renovarLicencia(LicenciaConducirVO nuevaLicencia) {
        requerido("licencia", nuevaLicencia);
        if (!nuevaLicencia.getFechaVencimiento().isAfter(licencia.getFechaVencimiento())) {
            throw new RenovacionDeDocumentoInvalidaException("la licencia de conducir");
        }
        this.licencia = nuevaLicencia;
    }

    /**
     * Reemplaza el certificado de antecedentes por uno emitido después del actual. Si el nuevo registra
     * antecedentes, el conductor sigue en su estado pero no puede hacer envíos.
     */
    public void actualizarCertificadoAntecedentes(CertificadoAntecedentesVO nuevoCertificado) {
        requerido("certificadoAntecedentes", nuevoCertificado);
        if (!nuevoCertificado.getFechaEmision().isAfter(certificadoAntecedentes.getFechaEmision())) {
            throw new RenovacionDeDocumentoInvalidaException("el certificado de antecedentes penales");
        }
        this.certificadoAntecedentes = nuevoCertificado;
    }

    /** Si su licencia le permite conducir ese tipo de vehículo. */
    public boolean puedeConducir(TipoVehiculo tipoVehiculo) {
        return licencia.habilitaPara(requerido("tipoVehiculo", tipoVehiculo));
    }

    /**
     * Licencia y certificado de antecedentes vigentes ese día, y el certificado no registra antecedentes.
     */
    public boolean tieneDocumentacionAlDiaEn(LocalDate fecha) {
        requerido("fecha", fecha);
        return licencia.estaVigenteEn(fecha)
                && certificadoAntecedentes.estaVigenteEn(fecha)
                && !certificadoAntecedentes.registraAntecedentes();
    }

    /** Habilitado y con toda su documentación al día ese día. */
    public boolean puedeRealizarEnviosEn(LocalDate fecha) {
        return estado == HABILITADO && tieneDocumentacionAlDiaEn(fecha);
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

    public DniVO getDni() {
        return dni;
    }

    public CuilVO getCuil() {
        return cuil;
    }

    public LicenciaConducirVO getLicencia() {
        return licencia;
    }

    public CertificadoAntecedentesVO getCertificadoAntecedentes() {
        return certificadoAntecedentes;
    }

    public EstadoConductor getEstado() {
        return estado;
    }

    public Optional<MotivoSuspensionVO> getMotivoSuspension() {
        return Optional.ofNullable(motivoSuspension);
    }
}
