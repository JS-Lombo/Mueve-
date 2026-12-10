package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.Clock;
import java.time.Year;

/**
 * Características descriptivas de un vehículo: marca, línea, color, año del modelo y capacidad de carga.
 */
@EqualsAndHashCode
public final class CaracteristicasVehiculoVO {

    public static final int ANIO_MINIMO = 1970;
    public static final int CAPACIDAD_MAXIMA_KG = 40_000;

    private final String marca;
    private final String linea;
    private final String color;
    private final int anioModelo;
    private final int capacidadCargaKg;

    private CaracteristicasVehiculoVO(String marca, String linea, String color, int anioModelo,
                                      int capacidadCargaKg, int anioActual) {
        this.marca = Valores.texto("marca", marca, 2, 40);
        this.linea = Valores.texto("linea", linea, 1, 40);
        this.color = Valores.texto("color", color, 3, 30);
        if (anioModelo < ANIO_MINIMO || anioModelo > anioActual + 1) {
            throw new ValorInvalidoException("anioModelo", "debe estar entre " + ANIO_MINIMO + " y " + (anioActual + 1));
        }
        if (capacidadCargaKg < 1 || capacidadCargaKg > CAPACIDAD_MAXIMA_KG) {
            throw new ValorInvalidoException("capacidadCargaKg", "debe estar entre 1 y " + CAPACIDAD_MAXIMA_KG + " kg");
        }
        this.anioModelo = anioModelo;
        this.capacidadCargaKg = capacidadCargaKg;
    }

    public static CaracteristicasVehiculoVO of(String marca, String linea, String color, int anioModelo,
                                               int capacidadCargaKg) {
        return of(marca, linea, color, anioModelo, capacidadCargaKg, Clock.systemDefaultZone());
    }

    public static CaracteristicasVehiculoVO of(String marca, String linea, String color, int anioModelo,
                                               int capacidadCargaKg, Clock reloj) {
        return new CaracteristicasVehiculoVO(marca, linea, color, anioModelo, capacidadCargaKg, Year.now(reloj).getValue());
    }

    public boolean puedeCargar(int pesoKg) {
        return pesoKg <= capacidadCargaKg;
    }

    public String getMarca() {
        return marca;
    }

    public String getLinea() {
        return linea;
    }

    public String getColor() {
        return color;
    }

    public int getAnioModelo() {
        return anioModelo;
    }

    public int getCapacidadCargaKg() {
        return capacidadCargaKg;
    }
}
