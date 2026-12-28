package com.mueve.app.autenticacion.usuario.command.registrarconductorcongoogle;

import com.mueve.app.autenticacion.shared.domain.vo.TipoDocumento;

import java.time.LocalDate;

/**
 * Datos para registrar un conductor con su cuenta de Google desde la app de conductores.
 *
 * <p>Si la persona ya está registrada (por ejemplo, como cliente) alcanza con el token: sus datos ya se conocen y
 * los que vengan acá se ignoran.
 *
 * @param tokenGoogle     ID token que la app obtuvo de Google
 * @param nombre          opcional: si viene, reemplaza al nombre de Google
 * @param apellido        opcional: si viene, reemplaza al apellido de Google
 * @param tipoDocumento   tipo de documento de identidad
 * @param numeroDocumento número de documento de identidad
 * @param telefono        teléfono de contacto
 * @param fechaNacimiento para comprobar la edad mínima
 */
public record RegistrarConductorConGoogleCommand(String tokenGoogle, String nombre, String apellido,
                                                 TipoDocumento tipoDocumento, String numeroDocumento,
                                                 String telefono, LocalDate fechaNacimiento) {
}
