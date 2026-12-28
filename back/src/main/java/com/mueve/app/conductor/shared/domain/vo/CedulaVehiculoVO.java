package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.conductor.shared.domain.revision.DocumentoVerificable;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Cédula de identificación del vehículo emitida por el Registro de la Propiedad Automotor: su número y
 * si el conductor es el titular o un usuario autorizado a conducirlo. No vence.
 */
@EqualsAndHashCode
public final class CedulaVehiculoVO implements DocumentoVerificable {

    private static final Pattern NUMERO = Pattern.compile("^[A-Z0-9]{6,12}$");

    private final String numero;
    private final boolean conductorEsTitular;

    private CedulaVehiculoVO(String numero, boolean conductorEsTitular) {
        if (numero == null || numero.isBlank()) {
            throw new ValorInvalidoException("numeroCedula", "es obligatorio");
        }
        String n = numero.replaceAll("[\\s\\-.]", "").toUpperCase(Locale.ROOT);
        if (!NUMERO.matcher(n).matches()) {
            throw new ValorInvalidoException("numeroCedula", "debe tener entre 6 y 12 letras o números");
        }
        this.numero = n;
        this.conductorEsTitular = conductorEsTitular;
    }

    /** Cédula del titular del vehículo. */
    public static CedulaVehiculoVO deTitular(String numero) {
        return new CedulaVehiculoVO(numero, true);
    }

    /** Cédula de un usuario autorizado a conducir el vehículo, que no es su titular. */
    public static CedulaVehiculoVO deAutorizado(String numero) {
        return new CedulaVehiculoVO(numero, false);
    }

    public static CedulaVehiculoVO of(String numero, boolean conductorEsTitular) {
        return new CedulaVehiculoVO(numero, conductorEsTitular);
    }

    @Override
    public String nombre() {
        return "la cédula del vehículo";
    }

    /** La cédula no vence. */
    @Override
    public boolean estaVigenteEn(LocalDate fecha) {
        return true;
    }

    public String getNumero() {
        return numero;
    }

    public boolean conductorEsTitular() {
        return conductorEsTitular;
    }
}
