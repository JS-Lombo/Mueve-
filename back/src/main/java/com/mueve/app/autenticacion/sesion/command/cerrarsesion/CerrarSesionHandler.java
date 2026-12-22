package com.mueve.app.autenticacion.sesion.command.cerrarsesion;

import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * Caso de uso: la persona cierra sesión en un dispositivo. A partir de ahí su refresh token no sirve; el token de
 * acceso que ya tenía vale hasta que vence (como máximo 15 minutos), así que la app debe borrarlo.
 *
 * <p>Es idempotente y no revela nada: si el token no corresponde a una sesión abierta, no pasa nada.
 */
@Service
public class CerrarSesionHandler {

    private final SesionRepositorio sesionRepositorio;
    private final Clock reloj;

    public CerrarSesionHandler(SesionRepositorio sesionRepositorio, Clock reloj) {
        this.sesionRepositorio = sesionRepositorio;
        this.reloj = reloj;
    }

    @TransaccionEscritura
    public void cerrarSesion(CerrarSesionCommand command) {
        TokenDeRenovacion.leer(command.refreshToken()).ifPresent(token ->
                sesionRepositorio.buscarPorId(token.sesionId())
                        .filter(sesion -> sesion.cerrarPorLaPersona(token.hash(), reloj.instant()))
                        .ifPresent(sesionRepositorio::guardar));
    }
}
