package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.evento.ConductorRegistrado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.DocumentoDeConductorPresentado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.DocumentoDeConductorRevisado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.EstadoDeConductorCambiado;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorConAntecedentesException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.DocumentacionNoVerificadaException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.IdentidadYaVerificadaException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.TransicionDeEstadoDeConductorInvalidaException;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.DocumentoPorVerificar;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.exception.RevisionDeDocumentoPropioException;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.EstadoDeRevision;
import com.mueve.app.conductor.shared.domain.revision.HistorialDeDocumento;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.revision.Presentacion;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.conductor.shared.domain.vo.MotivoSuspensionVO;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.modelo.RaizDeAgregado;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.HABILITADO;
import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.PENDIENTE_VERIFICACION;
import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.SUSPENDIDO;
import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Rol de conductor de una persona ({@link UsuarioId}): su documentación legal en Argentina (identidad, licencia de
 * conducir y certificado de antecedentes penales) y su habilitación para hacer envíos.
 *
 * <p>Relación uno a uno con el usuario (restricción única en {@code usuario_id}) y con su vehículo
 * (el agregado {@code Vehiculo} referencia a este conductor por {@link ConductorId}).
 *
 * <p>Cada documento se presenta, con sus fotos o su PDF, y se revisa por separado (ver {@link HistorialDeDocumento}).
 * El primero es la identidad: la licencia y el certificado pueden faltar hasta que se presenten.
 *
 * <p>Invariantes:
 * <ul>
 *   <li>Una vez aprobada, la identidad (DNI y CUIL) no cambia.</li>
 *   <li>Nadie revisa sus propios documentos. También puede revisarlos el sistema (ver {@link Revisor}).</li>
 *   <li>Solo se habilita con todos los documentos aprobados y vigentes.</li>
 *   <li>Tiene motivo de suspensión si y solo si está {@link EstadoConductor#SUSPENDIDO}.</li>
 * </ul>
 */
public final class Conductor extends RaizDeAgregado {

    private final ConductorId id;
    private final UsuarioId usuarioId;
    private HistorialDeDocumento<IdentidadVO> identidad;
    private HistorialDeDocumento<LicenciaConducirVO> licencia;
    private HistorialDeDocumento<CertificadoAntecedentesVO> certificadoAntecedentes;
    private EstadoConductor estado;
    private MotivoSuspensionVO motivoSuspension;

    @SuppressWarnings("java:S107") // el agregado se reconstruye con todos sus datos
    private Conductor(ConductorId id, Long version, UsuarioId usuarioId, HistorialDeDocumento<IdentidadVO> identidad,
                      HistorialDeDocumento<LicenciaConducirVO> licencia,
                      HistorialDeDocumento<CertificadoAntecedentesVO> certificadoAntecedentes,
                      EstadoConductor estado, MotivoSuspensionVO motivoSuspension) {
        super(version);
        this.id = requerido("id", id);
        this.usuarioId = requerido("usuarioId", usuarioId);
        this.identidad = requerido("identidad", identidad);
        if (identidad.ultima().isEmpty()) {
            throw new ValorInvalidoException("identidad", "es obligatoria");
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
     * Registra a una persona como conductor al presentar su identidad, el primer documento. Queda
     * {@link EstadoConductor#PENDIENTE_VERIFICACION}; la licencia y el certificado se presentan después.
     */
    public static Conductor registrar(ConductorId id, UsuarioId usuarioId, IdentidadVO identidad,
                                      List<ArchivoDeDocumento> archivos, Clock reloj) {
        Conductor conductor = new Conductor(id, null, usuarioId,
                HistorialDeDocumento.<IdentidadVO>vacio().presentar(identidad, exigirArchivos(archivos), reloj),
                HistorialDeDocumento.vacio(), HistorialDeDocumento.vacio(), PENDIENTE_VERIFICACION, null);
        conductor.registrarEvento(new ConductorRegistrado(id.valor(), usuarioId.valor(), reloj.instant()));
        conductor.registrarPresentacion(TipoDocumentoConductor.IDENTIDAD, conductor.identidad, reloj);
        return conductor;
    }

    /**
     * Reconstruye un conductor existente (desde persistencia). No genera eventos.
     */
    @SuppressWarnings("java:S107")
    public static Conductor reconstituir(ConductorId id, Long version, UsuarioId usuarioId,
                                         HistorialDeDocumento<IdentidadVO> identidad,
                                         HistorialDeDocumento<LicenciaConducirVO> licencia,
                                         HistorialDeDocumento<CertificadoAntecedentesVO> certificadoAntecedentes,
                                         EstadoConductor estado, MotivoSuspensionVO motivoSuspension) {
        return new Conductor(id, requerido("version", version), usuarioId, identidad, licencia,
                certificadoAntecedentes, estado, motivoSuspension);
    }

    /** Corrige el DNI y el CUIL. Solo mientras no estén aprobados. */
    public void presentarIdentidad(IdentidadVO nuevaIdentidad, List<ArchivoDeDocumento> archivos, Clock reloj) {
        if (identidad.aprobado().isPresent()) {
            throw new IdentidadYaVerificadaException();
        }
        this.identidad = identidad.presentar(nuevaIdentidad, exigirArchivos(archivos), reloj);
        registrarPresentacion(TipoDocumentoConductor.IDENTIDAD, identidad, reloj);
    }

    /** Presenta otra licencia, que tiene que vencer después de la aprobada. La anterior vale hasta aprobar la nueva. */
    public void presentarLicencia(LicenciaConducirVO nuevaLicencia, List<ArchivoDeDocumento> archivos, Clock reloj) {
        requerido("licencia", nuevaLicencia);
        licencia.aprobado()
                .filter(actual -> !nuevaLicencia.getFechaVencimiento().isAfter(actual.getFechaVencimiento()))
                .ifPresent(actual -> {
                    throw new RenovacionDeDocumentoInvalidaException(nuevaLicencia.nombre());
                });
        this.licencia = licencia.presentar(nuevaLicencia, exigirArchivos(archivos), reloj);
        registrarPresentacion(TipoDocumentoConductor.LICENCIA, licencia, reloj);
    }

    /** Presenta otro certificado, emitido después del aprobado. El anterior vale hasta aprobar el nuevo. */
    public void presentarCertificadoAntecedentes(CertificadoAntecedentesVO nuevoCertificado,
                                                 List<ArchivoDeDocumento> archivos, Clock reloj) {
        requerido("certificadoAntecedentes", nuevoCertificado);
        certificadoAntecedentes.aprobado()
                .filter(actual -> !nuevoCertificado.getFechaEmision().isAfter(actual.getFechaEmision()))
                .ifPresent(actual -> {
                    throw new RenovacionDeDocumentoInvalidaException(nuevoCertificado.nombre());
                });
        this.certificadoAntecedentes = certificadoAntecedentes.presentar(nuevoCertificado, exigirArchivos(archivos), reloj);
        registrarPresentacion(TipoDocumentoConductor.ANTECEDENTES, certificadoAntecedentes, reloj);
    }

    /** El revisor comprobó que esa presentación es real, está vigente y corresponde a la persona. */
    public void aprobarDocumento(TipoDocumentoConductor tipo, PresentacionId presentacionId, Revisor revisor,
                                 Clock reloj) {
        exigirRevisorAjeno(revisor);
        switch (requerido("tipoDocumento", tipo)) {
            case IDENTIDAD -> this.identidad = identidad.aprobar(presentacionId, revisor, reloj);
            case LICENCIA -> this.licencia = licencia.aprobar(presentacionId, revisor, reloj);
            case ANTECEDENTES ->
                    this.certificadoAntecedentes = certificadoAntecedentes.aprobar(presentacionId, revisor, reloj);
        }
        registrarRevision(tipo, revisor, reloj);
    }

    /**
     * El revisor rechaza esa presentación. Si la causa es grave el conductor deja de poder hacer envíos, aunque
     * tuviera un documento anterior aprobado.
     */
    public void rechazarDocumento(TipoDocumentoConductor tipo, PresentacionId presentacionId, Revisor revisor,
                                  MotivoDeRechazoVO motivo, Clock reloj) {
        exigirRevisorAjeno(revisor);
        requerido("motivoDeRechazo", motivo);
        if (motivo.getCausa() == CausaDeRechazo.REGISTRA_ANTECEDENTES && tipo != TipoDocumentoConductor.ANTECEDENTES) {
            throw new ValorInvalidoException("causaDeRechazo",
                    "REGISTRA_ANTECEDENTES solo corresponde al certificado de antecedentes");
        }
        switch (requerido("tipoDocumento", tipo)) {
            case IDENTIDAD -> this.identidad = identidad.rechazar(presentacionId, revisor, motivo, reloj);
            case LICENCIA -> this.licencia = licencia.rechazar(presentacionId, revisor, motivo, reloj);
            case ANTECEDENTES -> this.certificadoAntecedentes =
                    certificadoAntecedentes.rechazar(presentacionId, revisor, motivo, reloj);
        }
        registrarRevision(tipo, revisor, reloj);
    }

    /**
     * Con todos sus documentos aprobados y vigentes ese día, puede empezar a hacer envíos.
     */
    public void habilitar(LocalDate hoy) {
        if (certificadoAntecedentes.tieneRechazoSinResolverPor(CausaDeRechazo.REGISTRA_ANTECEDENTES)) {
            throw new ConductorConAntecedentesException(id);
        }
        exigirEstado("habilitar", EnumSet.of(PENDIENTE_VERIFICACION));
        List<String> faltantes = Arrays.stream(TipoDocumentoConductor.values())
                .filter(tipo -> !historialDe(tipo).estaAlDiaEn(hoy))
                .map(TipoDocumentoConductor::getNombre)
                .toList();
        if (!faltantes.isEmpty()) {
            throw new DocumentacionNoVerificadaException(faltantes);
        }
        cambiarEstado(HABILITADO, null);
    }

    public void suspender(MotivoSuspensionVO motivo) {
        requerido("motivoSuspension", motivo);
        exigirEstado("suspender", EnumSet.of(HABILITADO));
        cambiarEstado(SUSPENDIDO, motivo);
    }

    public void rehabilitar() {
        exigirEstado("rehabilitar", EnumSet.of(SUSPENDIDO));
        cambiarEstado(HABILITADO, null);
    }

    /**
     * Si su licencia (la aprobada o, si todavía no hay, la última presentada) le permite conducir ese vehículo.
     * Sin licencia presentada, ninguno.
     */
    public boolean puedeConducir(TipoVehiculo tipoVehiculo) {
        requerido("tipoVehiculo", tipoVehiculo);
        return getLicencia().filter(vigente -> vigente.habilitaPara(tipoVehiculo)).isPresent();
    }

    /** Lo necesario para verificar esa presentación. Vacío si ya no espera revisión. */
    public Optional<DocumentoPorVerificar> documentoPorVerificar(TipoDocumentoConductor tipo,
                                                                 PresentacionId presentacionId) {
        return historialDe(requerido("tipoDocumento", tipo)).ultima()
                .filter(ultima -> ultima.getEstado() == EstadoDeRevision.PENDIENTE
                        && ultima.getId().equals(presentacionId))
                .map(ultima -> new DocumentoPorVerificar(getIdentidad(), ultima.getDocumento(), ultima.getArchivos()));
    }

    /** Todos sus documentos aprobados y vigentes ese día. */
    public boolean tieneDocumentacionAlDiaEn(LocalDate fecha) {
        requerido("fecha", fecha);
        return documentos().allMatch(documento -> documento.estaAlDiaEn(fecha));
    }

    /** Habilitado y con toda su documentación al día ese día. */
    public boolean puedeRealizarEnviosEn(LocalDate fecha) {
        return estado == HABILITADO && tieneDocumentacionAlDiaEn(fecha);
    }

    private Stream<HistorialDeDocumento<?>> documentos() {
        return Stream.of(identidad, licencia, certificadoAntecedentes);
    }

    private HistorialDeDocumento<?> historialDe(TipoDocumentoConductor tipo) {
        return switch (tipo) {
            case IDENTIDAD -> identidad;
            case LICENCIA -> licencia;
            case ANTECEDENTES -> certificadoAntecedentes;
        };
    }

    /** Sin foto ni PDF el revisor no tiene qué comprobar. */
    private static List<ArchivoDeDocumento> exigirArchivos(List<ArchivoDeDocumento> archivos) {
        if (archivos == null || archivos.isEmpty()) {
            throw new ValorInvalidoException("archivos", "son obligatorios");
        }
        return archivos;
    }

    private void exigirRevisorAjeno(Revisor revisor) {
        if (requerido("revisor", revisor).es(usuarioId)) {
            throw new RevisionDeDocumentoPropioException();
        }
    }

    private void registrarPresentacion(TipoDocumentoConductor tipo, HistorialDeDocumento<?> historial, Clock reloj) {
        registrarEvento(new DocumentoDeConductorPresentado(id.valor(), tipo, historial.ultima().orElseThrow().getId().valor(),
                reloj.instant()));
    }

    private void registrarRevision(TipoDocumentoConductor tipo, Revisor revisor, Clock reloj) {
        Presentacion<?> revisada = historialDe(tipo).ultima().orElseThrow();
        registrarEvento(new DocumentoDeConductorRevisado(id.valor(), tipo, revisada.getId().valor(),
                revisada.getEstado(), revisada.getMotivoDeRechazo().map(MotivoDeRechazoVO::getCausa).orElse(null),
                revisor, reloj.instant()));
    }

    private void exigirEstado(String accion, Set<EstadoConductor> permitidos) {
        if (!permitidos.contains(estado)) {
            throw new TransicionDeEstadoDeConductorInvalidaException(accion, estado);
        }
    }

    private void cambiarEstado(EstadoConductor nuevoEstado, MotivoSuspensionVO motivo) {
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

    /** La identidad aprobada o, si todavía no hay, la última presentada. */
    public IdentidadVO getIdentidad() {
        return identidad.aprobadoOUltimo().orElseThrow();
    }

    /** La licencia aprobada o, si todavía no hay, la última presentada. Vacía si no presentó ninguna. */
    public Optional<LicenciaConducirVO> getLicencia() {
        return licencia.aprobadoOUltimo();
    }

    public HistorialDeDocumento<IdentidadVO> getHistorialIdentidad() {
        return identidad;
    }

    public HistorialDeDocumento<LicenciaConducirVO> getHistorialLicencia() {
        return licencia;
    }

    public HistorialDeDocumento<CertificadoAntecedentesVO> getHistorialCertificadoAntecedentes() {
        return certificadoAntecedentes;
    }

    public EstadoConductor getEstado() {
        return estado;
    }

    public Optional<MotivoSuspensionVO> getMotivoSuspension() {
        return Optional.ofNullable(motivoSuspension);
    }
}
