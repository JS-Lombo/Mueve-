package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.exception.RevisionDeDocumentoPropioException;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.HistorialDeDocumento;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.revision.Presentacion;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.vo.CaracteristicasVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.CedulaVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.DocumentacionVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.conductor.shared.domain.vo.PatenteVO;
import com.mueve.app.conductor.shared.domain.vo.RevisionTecnicaVO;
import com.mueve.app.conductor.shared.domain.vo.SeguroObligatorioVO;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.evento.DocumentoDeVehiculoPresentado;
import com.mueve.app.conductor.vehiculo.command.shared.domain.evento.DocumentoDeVehiculoRevisado;
import com.mueve.app.conductor.vehiculo.command.shared.domain.evento.VehiculoRegistrado;
import com.mueve.app.conductor.vehiculo.command.shared.domain.exception.VehiculoNoCompatibleConLicenciaException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.modelo.RaizDeAgregado;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Stream;

import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Vehículo con el que un conductor realiza envíos. Relación uno a uno con {@link Conductor}
 * (lo referencia por {@link ConductorId}; restricción única en {@code conductor_id}).
 *
 * <p>Cada documento se presenta y se revisa por separado (ver {@link HistorialDeDocumento}).
 *
 * <p>Invariantes:
 * <ul>
 *   <li>La patente y el tipo no cambian, y el formato de la patente corresponde al tipo (motocicleta o automotor).</li>
 *   <li>Al registrarlo, la licencia del conductor debe permitir conducir ese tipo de vehículo.</li>
 *   <li>Siempre tiene seguro obligatorio, revisión técnica (VTV o RTO) y cédula.</li>
 *   <li>Su conductor no revisa sus documentos.</li>
 * </ul>
 */
public final class Vehiculo extends RaizDeAgregado {

    private final VehiculoId id;
    private final ConductorId conductorId;
    private final PatenteVO patente;
    private final TipoVehiculo tipo;
    private final CaracteristicasVehiculoVO caracteristicas;
    private HistorialDeDocumento<SeguroObligatorioVO> seguro;
    private HistorialDeDocumento<RevisionTecnicaVO> revisionTecnica;
    private HistorialDeDocumento<CedulaVehiculoVO> cedula;

    @SuppressWarnings("java:S107") // el agregado se reconstruye con todos sus datos
    private Vehiculo(VehiculoId id, Long version, ConductorId conductorId, PatenteVO patente, TipoVehiculo tipo,
                     CaracteristicasVehiculoVO caracteristicas, HistorialDeDocumento<SeguroObligatorioVO> seguro,
                     HistorialDeDocumento<RevisionTecnicaVO> revisionTecnica,
                     HistorialDeDocumento<CedulaVehiculoVO> cedula) {
        super(version);
        this.id = requerido("id", id);
        this.conductorId = requerido("conductorId", conductorId);
        this.patente = requerido("patente", patente);
        this.tipo = requerido("tipoVehiculo", tipo);
        if (tipo.esMotocicleta() != patente.esDeMotocicleta()) {
            throw new ValorInvalidoException("patente", "el formato de la patente " + patente + " no corresponde a un " + tipo);
        }
        this.caracteristicas = requerido("caracteristicas", caracteristicas);
        this.seguro = requerido("seguro", seguro);
        this.revisionTecnica = requerido("revisionTecnica", revisionTecnica);
        this.cedula = requerido("cedula", cedula);
    }

    /**
     * Registra el vehículo de un conductor, comprobando que su licencia le permita conducirlo. Todos sus documentos
     * quedan pendientes de revisión.
     */
    public static Vehiculo registrarPara(VehiculoId id, Conductor conductor, PatenteVO patente, TipoVehiculo tipo,
                                         CaracteristicasVehiculoVO caracteristicas,
                                         DocumentacionVehiculoVO documentacion, Clock reloj) {
        requerido("conductor", conductor);
        requerido("tipoVehiculo", tipo);
        if (!conductor.puedeConducir(tipo)) {
            throw new VehiculoNoCompatibleConLicenciaException(tipo,
                    conductor.getLicencia().map(LicenciaConducirVO::getClases).orElse(Set.of()));
        }
        requerido("documentacion", documentacion);
        Vehiculo vehiculo = new Vehiculo(id, null, conductor.getId(), patente, tipo, caracteristicas,
                HistorialDeDocumento.iniciarCon(documentacion.getSeguro(), reloj),
                HistorialDeDocumento.iniciarCon(documentacion.getRevisionTecnica(), reloj),
                HistorialDeDocumento.iniciarCon(documentacion.getCedula(), reloj));
        vehiculo.registrarEvento(new VehiculoRegistrado(id.valor(), conductor.getId().valor(), patente.getValor(), reloj.instant()));
        return vehiculo;
    }

    /**
     * Reconstruye un vehículo existente (desde persistencia). No genera eventos.
     */
    @SuppressWarnings("java:S107")
    public static Vehiculo reconstituir(VehiculoId id, Long version, ConductorId conductorId, PatenteVO patente,
                                        TipoVehiculo tipo, CaracteristicasVehiculoVO caracteristicas,
                                        HistorialDeDocumento<SeguroObligatorioVO> seguro,
                                        HistorialDeDocumento<RevisionTecnicaVO> revisionTecnica,
                                        HistorialDeDocumento<CedulaVehiculoVO> cedula) {
        return new Vehiculo(id, requerido("version", version), conductorId, patente, tipo, caracteristicas, seguro,
                revisionTecnica, cedula);
    }

    /** Presenta otra póliza, que tiene que vencer después de la aprobada. La anterior vale hasta aprobar la nueva. */
    public void presentarSeguro(SeguroObligatorioVO nuevoSeguro, Clock reloj) {
        requerido("seguro", nuevoSeguro);
        seguro.aprobado()
                .filter(actual -> !nuevoSeguro.getFechaVencimiento().isAfter(actual.getFechaVencimiento()))
                .ifPresent(actual -> {
                    throw new RenovacionDeDocumentoInvalidaException(nuevoSeguro.nombre());
                });
        this.seguro = seguro.presentar(nuevoSeguro, reloj);
        registrarPresentacion(TipoDocumentoVehiculo.SEGURO, reloj);
    }

    /** Presenta otra VTV o RTO, que tiene que vencer después de la aprobada. La anterior vale hasta aprobar la nueva. */
    public void presentarRevisionTecnica(RevisionTecnicaVO nuevaRevision, Clock reloj) {
        requerido("revisionTecnica", nuevaRevision);
        revisionTecnica.aprobado()
                .filter(actual -> !nuevaRevision.getFechaVencimiento().isAfter(actual.getFechaVencimiento()))
                .ifPresent(actual -> {
                    throw new RenovacionDeDocumentoInvalidaException(nuevaRevision.nombre());
                });
        this.revisionTecnica = revisionTecnica.presentar(nuevaRevision, reloj);
        registrarPresentacion(TipoDocumentoVehiculo.REVISION_TECNICA, reloj);
    }

    /** Presenta otra cédula, por ejemplo al pasar de autorizado a titular. */
    public void presentarCedula(CedulaVehiculoVO nuevaCedula, Clock reloj) {
        this.cedula = cedula.presentar(nuevaCedula, reloj);
        registrarPresentacion(TipoDocumentoVehiculo.CEDULA, reloj);
    }

    /**
     * El revisor comprobó que esa presentación es real, está vigente y corresponde al vehículo.
     *
     * @param conductor el conductor de este vehículo, que no puede ser quien revisa
     */
    public void aprobarDocumento(TipoDocumentoVehiculo tipoDocumento, PresentacionId presentacionId, Conductor conductor,
                                 UsuarioId revisor, Clock reloj) {
        exigirRevisorAjeno(conductor, revisor);
        switch (requerido("tipoDocumento", tipoDocumento)) {
            case SEGURO -> this.seguro = seguro.aprobar(presentacionId, revisor, reloj);
            case REVISION_TECNICA -> this.revisionTecnica = revisionTecnica.aprobar(presentacionId, revisor, reloj);
            case CEDULA -> this.cedula = cedula.aprobar(presentacionId, revisor, reloj);
        }
        registrarRevision(tipoDocumento, revisor, reloj);
    }

    /**
     * El revisor rechaza esa presentación. Si la causa es grave el vehículo deja de estar en regla, aunque tuviera un
     * documento anterior aprobado.
     *
     * @param conductor el conductor de este vehículo, que no puede ser quien revisa
     */
    public void rechazarDocumento(TipoDocumentoVehiculo tipoDocumento, PresentacionId presentacionId, Conductor conductor,
                                  UsuarioId revisor, MotivoDeRechazoVO motivo, Clock reloj) {
        exigirRevisorAjeno(conductor, revisor);
        if (requerido("motivoDeRechazo", motivo).getCausa() == CausaDeRechazo.REGISTRA_ANTECEDENTES) {
            throw new ValorInvalidoException("causaDeRechazo",
                    "REGISTRA_ANTECEDENTES solo corresponde al certificado de antecedentes");
        }
        switch (requerido("tipoDocumento", tipoDocumento)) {
            case SEGURO -> this.seguro = seguro.rechazar(presentacionId, revisor, motivo, reloj);
            case REVISION_TECNICA ->
                    this.revisionTecnica = revisionTecnica.rechazar(presentacionId, revisor, motivo, reloj);
            case CEDULA -> this.cedula = cedula.rechazar(presentacionId, revisor, motivo, reloj);
        }
        registrarRevision(tipoDocumento, revisor, reloj);
    }

    /** Seguro, revisión técnica y cédula aprobados y vigentes ese día. */
    public boolean estaEnReglaEn(LocalDate fecha) {
        return Stream.of(seguro, revisionTecnica, cedula).allMatch(documento -> documento.estaAlDiaEn(fecha));
    }

    private HistorialDeDocumento<?> historialDe(TipoDocumentoVehiculo tipoDocumento) {
        return switch (tipoDocumento) {
            case SEGURO -> seguro;
            case REVISION_TECNICA -> revisionTecnica;
            case CEDULA -> cedula;
        };
    }

    private void exigirRevisorAjeno(Conductor conductor, UsuarioId revisor) {
        requerido("revisor", revisor);
        if (!requerido("conductor", conductor).getId().equals(conductorId)) {
            throw new ValorInvalidoException("conductor", "no es el conductor de este vehículo");
        }
        if (revisor.equals(conductor.getUsuarioId())) {
            throw new RevisionDeDocumentoPropioException();
        }
    }

    private void registrarPresentacion(TipoDocumentoVehiculo tipoDocumento, Clock reloj) {
        registrarEvento(new DocumentoDeVehiculoPresentado(id.valor(), tipoDocumento,
                historialDe(tipoDocumento).ultima().orElseThrow().getId().valor(), reloj.instant()));
    }

    private void registrarRevision(TipoDocumentoVehiculo tipoDocumento, UsuarioId revisor, Clock reloj) {
        Presentacion<?> revisada = historialDe(tipoDocumento).ultima().orElseThrow();
        registrarEvento(new DocumentoDeVehiculoRevisado(id.valor(), tipoDocumento, revisada.getId().valor(),
                revisada.getEstado(), revisada.getMotivoDeRechazo().map(MotivoDeRechazoVO::getCausa).orElse(null),
                revisor.valor(), reloj.instant()));
    }

    public boolean puedeCargar(int pesoKg) {
        return caracteristicas.puedeCargar(pesoKg);
    }

    public VehiculoId getId() {
        return id;
    }

    public ConductorId getConductorId() {
        return conductorId;
    }

    public PatenteVO getPatente() {
        return patente;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }

    public CaracteristicasVehiculoVO getCaracteristicas() {
        return caracteristicas;
    }

    public HistorialDeDocumento<SeguroObligatorioVO> getHistorialSeguro() {
        return seguro;
    }

    public HistorialDeDocumento<RevisionTecnicaVO> getHistorialRevisionTecnica() {
        return revisionTecnica;
    }

    public HistorialDeDocumento<CedulaVehiculoVO> getHistorialCedula() {
        return cedula;
    }
}
