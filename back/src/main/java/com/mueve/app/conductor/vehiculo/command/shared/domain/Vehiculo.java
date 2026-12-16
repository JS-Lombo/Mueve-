package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.shared.domain.vo.CaracteristicasVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.DocumentacionVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.PatenteVO;
import com.mueve.app.conductor.shared.domain.vo.RevisionTecnicaVO;
import com.mueve.app.conductor.shared.domain.vo.SeguroObligatorioVO;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.evento.VehiculoRegistrado;
import com.mueve.app.conductor.vehiculo.command.shared.domain.exception.VehiculoNoCompatibleConLicenciaException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.modelo.RaizDeAgregado;

import java.time.Instant;
import java.time.LocalDate;

import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Vehículo con el que un conductor realiza envíos. Relación uno a uno con {@link Conductor}
 * (lo referencia por {@link ConductorId}; restricción única en {@code conductor_id}).
 *
 * <p>Invariantes:
 * <ul>
 *   <li>La patente y el tipo no cambian, y el formato de la patente corresponde al tipo (motocicleta o automotor).</li>
 *   <li>Al registrarlo, la licencia del conductor debe permitir conducir ese tipo de vehículo.</li>
 *   <li>Siempre tiene seguro obligatorio, revisión técnica (VTV o RTO) y cédula.</li>
 * </ul>
 */
public final class Vehiculo extends RaizDeAgregado {

    private final VehiculoId id;
    private final ConductorId conductorId;
    private final PatenteVO patente;
    private final TipoVehiculo tipo;
    private final CaracteristicasVehiculoVO caracteristicas;
    private DocumentacionVehiculoVO documentacion;

    private Vehiculo(VehiculoId id, Long version, ConductorId conductorId, PatenteVO patente, TipoVehiculo tipo,
                     CaracteristicasVehiculoVO caracteristicas, DocumentacionVehiculoVO documentacion) {
        super(version);
        this.id = requerido("id", id);
        this.conductorId = requerido("conductorId", conductorId);
        this.patente = requerido("patente", patente);
        this.tipo = requerido("tipoVehiculo", tipo);
        if (tipo.esMotocicleta() != patente.esDeMotocicleta()) {
            throw new ValorInvalidoException("patente", "el formato de la patente " + patente + " no corresponde a un " + tipo);
        }
        this.caracteristicas = requerido("caracteristicas", caracteristicas);
        this.documentacion = requerido("documentacion", documentacion);
    }

    /**
     * Registra el vehículo de un conductor, comprobando que su licencia le permita conducirlo.
     */
    public static Vehiculo registrarPara(VehiculoId id, Conductor conductor, PatenteVO patente, TipoVehiculo tipo,
                                         CaracteristicasVehiculoVO caracteristicas,
                                         DocumentacionVehiculoVO documentacion) {
        requerido("conductor", conductor);
        requerido("tipoVehiculo", tipo);
        if (!conductor.puedeConducir(tipo)) {
            throw new VehiculoNoCompatibleConLicenciaException(tipo, conductor.getLicencia().getClases());
        }
        Vehiculo vehiculo = new Vehiculo(id, null, conductor.getId(), patente, tipo, caracteristicas, documentacion);
        vehiculo.registrarEvento(new VehiculoRegistrado(id.valor(), conductor.getId().valor(), patente.getValor(), Instant.now()));
        return vehiculo;
    }

    /**
     * Reconstruye un vehículo existente (desde persistencia). No genera eventos.
     */
    public static Vehiculo reconstituir(VehiculoId id, Long version, ConductorId conductorId, PatenteVO patente,
                                        TipoVehiculo tipo, CaracteristicasVehiculoVO caracteristicas,
                                        DocumentacionVehiculoVO documentacion) {
        return new Vehiculo(id, requerido("version", version), conductorId, patente, tipo, caracteristicas, documentacion);
    }

    /** Nueva póliza del seguro obligatorio; debe vencer después de la actual. */
    public void renovarSeguro(SeguroObligatorioVO nuevoSeguro) {
        this.documentacion = documentacion.conSeguroRenovado(nuevoSeguro);
    }

    /** Nueva VTV o RTO aprobada; debe vencer después de la actual. */
    public void renovarRevisionTecnica(RevisionTecnicaVO nuevaRevision) {
        this.documentacion = documentacion.conRevisionTecnicaRenovada(nuevaRevision);
    }

    /** Seguro obligatorio y revisión técnica vigentes ese día. */
    public boolean estaEnReglaEn(LocalDate fecha) {
        return documentacion.estaAlDiaEn(fecha);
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

    public DocumentacionVehiculoVO getDocumentacion() {
        return documentacion;
    }
}
