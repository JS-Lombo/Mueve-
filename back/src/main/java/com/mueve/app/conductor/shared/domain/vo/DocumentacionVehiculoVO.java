package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Vencimientos de los documentos obligatorios del vehículo: SOAT y revisión técnico-mecánica.
 * Inmutable: renovar devuelve una nueva documentación.
 */
@EqualsAndHashCode
public final class DocumentacionVehiculoVO {

    private final LocalDate vencimientoSoat;
    private final LocalDate vencimientoRevisionTecnicoMecanica;

    private DocumentacionVehiculoVO(LocalDate vencimientoSoat, LocalDate vencimientoRevisionTecnicoMecanica) {
        this.vencimientoSoat = Valores.requerido("vencimientoSoat", vencimientoSoat);
        this.vencimientoRevisionTecnicoMecanica =
                Valores.requerido("vencimientoRevisionTecnicoMecanica", vencimientoRevisionTecnicoMecanica);
    }

    public static DocumentacionVehiculoVO of(LocalDate vencimientoSoat, LocalDate vencimientoRevisionTecnicoMecanica) {
        return new DocumentacionVehiculoVO(vencimientoSoat, vencimientoRevisionTecnicoMecanica);
    }

    /** SOAT y revisión vigentes ese día (inclusive). */
    public boolean estaAlDiaEn(LocalDate fecha) {
        return !fecha.isAfter(vencimientoSoat) && !fecha.isAfter(vencimientoRevisionTecnicoMecanica);
    }

    public DocumentacionVehiculoVO conSoatRenovadoHasta(LocalDate nuevoVencimiento) {
        Valores.requerido("vencimientoSoat", nuevoVencimiento);
        if (!nuevoVencimiento.isAfter(vencimientoSoat)) {
            throw new RenovacionDeDocumentoInvalidaException("el SOAT");
        }
        return new DocumentacionVehiculoVO(nuevoVencimiento, vencimientoRevisionTecnicoMecanica);
    }

    public DocumentacionVehiculoVO conRevisionTecnicoMecanicaRenovadaHasta(LocalDate nuevoVencimiento) {
        Valores.requerido("vencimientoRevisionTecnicoMecanica", nuevoVencimiento);
        if (!nuevoVencimiento.isAfter(vencimientoRevisionTecnicoMecanica)) {
            throw new RenovacionDeDocumentoInvalidaException("la revisión técnico-mecánica");
        }
        return new DocumentacionVehiculoVO(vencimientoSoat, nuevoVencimiento);
    }

    public LocalDate getVencimientoSoat() {
        return vencimientoSoat;
    }

    public LocalDate getVencimientoRevisionTecnicoMecanica() {
        return vencimientoRevisionTecnicoMecanica;
    }
}
