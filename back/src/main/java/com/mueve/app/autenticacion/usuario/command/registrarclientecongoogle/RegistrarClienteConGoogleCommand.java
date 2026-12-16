package com.mueve.app.autenticacion.usuario.command.registrarclientecongoogle;

import com.mueve.app.autenticacion.shared.domain.vo.TipoDocumento;

import java.time.LocalDate;

/**
 * Datos para registrar un cliente que inició sesión con Google en la app de clientes. Google da el correo
 * (verificado) y, si los tiene, nombre y apellido; el resto lo completa la persona en la app.
 *
 * @param tokenGoogle     ID token que la app obtuvo de Google
 * @param nombre          opcional: si viene, reemplaza al nombre de Google
 * @param apellido        opcional: si viene, reemplaza al apellido de Google
 * @param tipoDocumento   tipo de documento de identidad
 * @param numeroDocumento número de documento de identidad
 * @param telefono        teléfono de contacto
 * @param fechaNacimiento para comprobar la edad mínima
 */
public record RegistrarClienteConGoogleCommand(String tokenGoogle, String nombre, String apellido,
                                               TipoDocumento tipoDocumento, String numeroDocumento,
                                               String telefono, LocalDate fechaNacimiento) {
}
