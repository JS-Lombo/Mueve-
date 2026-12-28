package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.shared.domain.vo.CaracteristicasVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.CedulaVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.DocumentacionVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.PatenteVO;
import com.mueve.app.conductor.shared.domain.vo.RevisionTecnicaVO;
import com.mueve.app.conductor.shared.domain.vo.SeguroObligatorioVO;
import com.mueve.app.conductor.shared.domain.vo.TipoRevisionTecnica;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Object Mother de vehículos. La patente es aleatoria (formato Mercosur) para no chocar con la restricción UNIQUE.
 */
public final class VehiculoMadre {

    public static final LocalDate VENCIMIENTO_SEGURO = LocalDate.of(2027, 3, 31);
    public static final LocalDate VENCIMIENTO_VTV = LocalDate.of(2027, 8, 15);

    private VehiculoMadre() {
    }

    private static char unaLetra() {
        return (char) ThreadLocalRandom.current().nextInt('A', 'Z' + 1);
    }

    /** Patente Mercosur de automotor: {@code AB123CD}. */
    public static PatenteVO unaPatenteDeAuto() {
        return PatenteVO.of("" + unaLetra() + unaLetra()
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000)) + unaLetra() + unaLetra());
    }

    /** Patente Mercosur de motocicleta: {@code A123BCD}. */
    public static PatenteVO unaPatenteDeMoto() {
        return PatenteVO.of("" + unaLetra() + String.format("%03d", ThreadLocalRandom.current().nextInt(1000))
                + unaLetra() + unaLetra() + unaLetra());
    }

    public static CaracteristicasVehiculoVO unasCaracteristicas() {
        return CaracteristicasVehiculoVO.of("Renault", "Kangoo", "Blanco", 2022, 650);
    }

    public static DocumentacionVehiculoVO unaDocumentacion() {
        return DocumentacionVehiculoVO.of(
                SeguroObligatorioVO.of("La Segunda", "POL-" + ThreadLocalRandom.current().nextInt(100_000, 999_999),
                        VENCIMIENTO_SEGURO),
                RevisionTecnicaVO.of(TipoRevisionTecnica.VTV, VENCIMIENTO_VTV),
                CedulaVehiculoVO.deTitular("AB" + ThreadLocalRandom.current().nextInt(100_000, 999_999)));
    }

    public static Vehiculo unAutoDe(Conductor conductor) {
        return Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, unaPatenteDeAuto(), TipoVehiculo.AUTO,
                unasCaracteristicas(), unaDocumentacion(), ConductorMadre.RELOJ);
    }

    /** Aprueba la última presentación de ese documento. */
    public static void aprobar(Vehiculo vehiculo, Conductor conductor, TipoDocumentoVehiculo tipo) {
        vehiculo.aprobarDocumento(tipo, switch (tipo) {
            case SEGURO -> vehiculo.getHistorialSeguro().ultima().orElseThrow().getId();
            case REVISION_TECNICA -> vehiculo.getHistorialRevisionTecnica().ultima().orElseThrow().getId();
            case CEDULA -> vehiculo.getHistorialCedula().ultima().orElseThrow().getId();
        }, conductor, ConductorMadre.REVISOR, ConductorMadre.RELOJ);
    }

    public static Vehiculo unAutoEnReglaDe(Conductor conductor) {
        Vehiculo vehiculo = unAutoDe(conductor);
        for (TipoDocumentoVehiculo tipo : TipoDocumentoVehiculo.values()) {
            aprobar(vehiculo, conductor, tipo);
        }
        vehiculo.extraerEventos();
        return vehiculo;
    }
}
