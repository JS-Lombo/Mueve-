package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.shared.domain.vo.CaracteristicasVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.DocumentacionVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.PlacaVO;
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
 *   <li>La placa y el tipo no cambian, y el formato de la placa corresponde al tipo (motocicleta o automóvil).</li>
 *   <li>Al registrarlo, la licencia del conductor debe permitir conducir ese tipo de vehículo.</li>
 * </ul>
 */
public final class Vehiculo extends RaizDeAgregado {

    private final VehiculoId id;
    private final ConductorId conductorId;
    private final PlacaVO placa;
    private final TipoVehiculo tipo;
    private final CaracteristicasVehiculoVO caracteristicas;
    private DocumentacionVehiculoVO documentacion;

    private Vehiculo(VehiculoId id, Long version, ConductorId conductorId, PlacaVO placa, TipoVehiculo tipo,
                     CaracteristicasVehiculoVO caracteristicas, DocumentacionVehiculoVO documentacion) {
        super(version);
        this.id = requerido("id", id);
        this.conductorId = requerido("conductorId", conductorId);
        this.placa = requerido("placa", placa);
        this.tipo = requerido("tipoVehiculo", tipo);
        if (tipo.esMotocicleta() != placa.esDeMotocicleta()) {
            throw new ValorInvalidoException("placa", "el formato de la placa " + placa + " no corresponde a un " + tipo);
        }
        this.caracteristicas = requerido("caracteristicas", caracteristicas);
        this.documentacion = requerido("documentacion", documentacion);
    }

    /**
     * Registra el vehículo de un conductor, comprobando que su licencia le permita conducirlo.
     */
    public static Vehiculo registrarPara(VehiculoId id, Conductor conductor, PlacaVO placa, TipoVehiculo tipo,
                                         CaracteristicasVehiculoVO caracteristicas,
                                         DocumentacionVehiculoVO documentacion) {
        requerido("conductor", conductor);
        requerido("tipoVehiculo", tipo);
        if (!conductor.puedeConducir(tipo)) {
            throw new VehiculoNoCompatibleConLicenciaException(tipo, conductor.getLicencia().getCategorias());
        }
        Vehiculo vehiculo = new Vehiculo(id, null, conductor.getId(), placa, tipo, caracteristicas, documentacion);
        vehiculo.registrarEvento(new VehiculoRegistrado(id.valor(), conductor.getId().valor(), placa.getValor(), Instant.now()));
        return vehiculo;
    }

    /**
     * Reconstruye un vehículo existente (desde persistencia). No genera eventos.
     */
    public static Vehiculo reconstituir(VehiculoId id, Long version, ConductorId conductorId, PlacaVO placa,
                                        TipoVehiculo tipo, CaracteristicasVehiculoVO caracteristicas,
                                        DocumentacionVehiculoVO documentacion) {
        return new Vehiculo(id, requerido("version", version), conductorId, placa, tipo, caracteristicas, documentacion);
    }

    public void renovarSoat(LocalDate nuevoVencimiento) {
        this.documentacion = documentacion.conSoatRenovadoHasta(nuevoVencimiento);
    }

    public void renovarRevisionTecnicoMecanica(LocalDate nuevoVencimiento) {
        this.documentacion = documentacion.conRevisionTecnicoMecanicaRenovadaHasta(nuevoVencimiento);
    }

    /** SOAT y revisión técnico-mecánica vigentes ese día. */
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

    public PlacaVO getPlaca() {
        return placa;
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
