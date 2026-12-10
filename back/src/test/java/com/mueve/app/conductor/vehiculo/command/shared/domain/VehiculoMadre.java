package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.shared.domain.vo.CaracteristicasVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.DocumentacionVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.PlacaVO;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Object Mother de vehículos. La placa es aleatoria para no chocar con la restricción UNIQUE.
 */
public final class VehiculoMadre {

    public static final LocalDate VENCIMIENTO_SOAT = LocalDate.of(2027, 3, 31);
    public static final LocalDate VENCIMIENTO_REVISION = LocalDate.of(2027, 8, 15);

    private VehiculoMadre() {
    }

    public static PlacaVO unaPlacaDeCarro() {
        ThreadLocalRandom aleatorio = ThreadLocalRandom.current();
        String letras = "" + (char) aleatorio.nextInt('A', 'Z' + 1) + (char) aleatorio.nextInt('A', 'Z' + 1)
                + (char) aleatorio.nextInt('A', 'Z' + 1);
        return PlacaVO.of(letras + String.format("%03d", aleatorio.nextInt(1000)));
    }

    public static CaracteristicasVehiculoVO unasCaracteristicas() {
        return CaracteristicasVehiculoVO.of("Renault", "Kangoo", "Blanco", 2022, 650);
    }

    public static DocumentacionVehiculoVO unaDocumentacion() {
        return DocumentacionVehiculoVO.of(VENCIMIENTO_SOAT, VENCIMIENTO_REVISION);
    }

    public static Vehiculo unCarroDe(Conductor conductor) {
        return Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, unaPlacaDeCarro(), TipoVehiculo.CARRO,
                unasCaracteristicas(), unaDocumentacion());
    }
}
