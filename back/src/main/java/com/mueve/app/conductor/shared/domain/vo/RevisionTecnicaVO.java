package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.conductor.shared.domain.revision.DocumentoVerificable;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Revisión técnica vigente del vehículo (VTV o RTO) y su fecha de vencimiento.
 */
@EqualsAndHashCode
public final class RevisionTecnicaVO implements DocumentoVerificable {

    private final TipoRevisionTecnica tipo;
    private final LocalDate fechaVencimiento;

    private RevisionTecnicaVO(TipoRevisionTecnica tipo, LocalDate fechaVencimiento) {
        this.tipo = Valores.requerido("tipoRevisionTecnica", tipo);
        this.fechaVencimiento = Valores.requerido("vencimientoRevisionTecnica", fechaVencimiento);
    }

    public static RevisionTecnicaVO of(TipoRevisionTecnica tipo, LocalDate fechaVencimiento) {
        return new RevisionTecnicaVO(tipo, fechaVencimiento);
    }

    @Override
    public String nombre() {
        return "la revisión técnica";
    }

    /** Vigente hasta el día de vencimiento, inclusive. */
    @Override
    public boolean estaVigenteEn(LocalDate fecha) {
        return !fecha.isAfter(fechaVencimiento);
    }

    public TipoRevisionTecnica getTipo() {
        return tipo;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }
}
