package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.conductor.shared.domain.revision.DocumentoVerificable;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Identidad legal de una persona en Argentina: su DNI y su CUIL, que tiene que contener ese DNI.
 */
@EqualsAndHashCode
public final class IdentidadVO implements DocumentoVerificable {

    private final DniVO dni;
    private final CuilVO cuil;

    private IdentidadVO(DniVO dni, CuilVO cuil) {
        this.dni = Valores.requerido("dni", dni);
        this.cuil = Valores.requerido("cuil", cuil);
        if (!cuil.correspondeA(dni)) {
            throw new ValorInvalidoException("cuil", "el CUIL " + cuil + " no corresponde al DNI " + dni);
        }
    }

    public static IdentidadVO of(DniVO dni, CuilVO cuil) {
        return new IdentidadVO(dni, cuil);
    }

    /** El CUIL ya contiene el DNI, así que alcanza para reconstruir la identidad. */
    public static IdentidadVO deCuil(CuilVO cuil) {
        Valores.requerido("cuil", cuil);
        return new IdentidadVO(DniVO.of(cuil.getValor().substring(2, 10)), cuil);
    }

    @Override
    public String nombre() {
        return "el DNI";
    }

    /** La identidad no vence. */
    @Override
    public boolean estaVigenteEn(LocalDate fecha) {
        return true;
    }

    public DniVO getDni() {
        return dni;
    }

    public CuilVO getCuil() {
        return cuil;
    }
}
