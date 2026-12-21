package com.mueve.app.autenticacion.usuario.command.shared.domain;

import com.mueve.app.autenticacion.shared.domain.vo.ApellidoUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.DocumentoIdentidadVO;
import com.mueve.app.autenticacion.shared.domain.vo.FechaNacimientoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.shared.domain.vo.NombreUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.TelefonoVO;
import com.mueve.app.autenticacion.shared.domain.vo.TipoDocumento;
import com.mueve.app.shared.domain.identificador.UsuarioId;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Object Mother: crea usuarios válidos para las pruebas. Correo y documento son únicos en cada llamada
 * para que las pruebas de integración no choquen con las restricciones UNIQUE.
 */
public final class UsuarioMadre {

    private UsuarioMadre() {
    }

    public static Usuario unUsuarioNuevo() {
        long sufijo = ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L);
        return Usuario.registrar(
                UsuarioId.nuevo(),
                NombreUsuarioVO.of("Ana María"),
                ApellidoUsuarioVO.of("Gómez Pérez"),
                DocumentoIdentidadVO.of(TipoDocumento.DNI, unDniAlAzar()),
                CorreoElectronicoVO.of("ana." + sufijo + "@mueve.com"),
                TelefonoVO.of("+5491123456789"),
                FechaNacimientoVO.of(LocalDate.of(1995, 4, 12)));
    }

    public static Usuario unUsuarioConGoogle(IdentificadorGoogleVO cuentaGoogle, LocalDate fechaNacimiento, LocalDate hoy) {
        long sufijo = ThreadLocalRandom.current().nextLong(10_000_000L, 99_999_999L);
        return Usuario.registrarConGoogle(
                UsuarioId.nuevo(),
                cuentaGoogle,
                NombreUsuarioVO.of("Ana"),
                ApellidoUsuarioVO.of("Gómez"),
                DocumentoIdentidadVO.of(TipoDocumento.DNI, String.valueOf(sufijo)),
                CorreoElectronicoVO.of("ana." + sufijo + "@gmail.com"),
                TelefonoVO.of("+5491123456789"),
                FechaNacimientoVO.of(fechaNacimiento),
                hoy);
    }

    /** DNI de 8 dígitos al azar, para no chocar con la restricción UNIQUE en las pruebas de integración. */
    public static String unDniAlAzar() {
        return String.valueOf(ThreadLocalRandom.current().nextLong(10_000_000L, 99_999_999L));
    }
}
