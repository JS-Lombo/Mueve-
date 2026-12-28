package com.mueve.app.autenticacion.usuario.command.shared.registro;

import com.mueve.app.autenticacion.shared.domain.vo.TipoDocumento;

import java.time.LocalDate;

/**
 * Datos que completa la persona en la app al registrarse, sin importar desde cuál lo hace. El nombre y el
 * apellido son opcionales: si faltan se usan los de Google.
 */
public record DatosDePersona(String nombre, String apellido, TipoDocumento tipoDocumento, String numeroDocumento,
                             String telefono, LocalDate fechaNacimiento) {
}
