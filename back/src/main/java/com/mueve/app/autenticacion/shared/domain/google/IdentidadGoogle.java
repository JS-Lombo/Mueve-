package com.mueve.app.autenticacion.shared.domain.google;

import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.shared.domain.vo.Valores;

/**
 * Datos de una cuenta de Google ya verificada: su identificador, su correo (verificado por Google) y,
 * si Google los informa, nombre y apellido ({@code null} si no los tiene).
 */
public record IdentidadGoogle(IdentificadorGoogleVO identificador, CorreoElectronicoVO correoElectronico,
                              String nombre, String apellido) {

    public IdentidadGoogle {
        Valores.requerido("identificadorGoogle", identificador);
        Valores.requerido("correoElectronico", correoElectronico);
    }
}
