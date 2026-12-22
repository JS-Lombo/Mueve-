package com.mueve.app.autenticacion.sesion.command.renovarsesion;

import com.mueve.app.autenticacion.sesion.command.shared.domain.exception.SesionNoVigenteException;
import com.mueve.app.autenticacion.sesion.command.shared.infrastructure.web.RespuestaDeSesion;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;

/**
 * Adaptador de entrada HTTP de la renovación de sesión. Es público: la app lo llama cuando el token de acceso
 * venció, con el refresh token.
 */
@RestController
@RequestMapping(RenovarSesionController.RUTA)
public class RenovarSesionController {

    public static final String RUTA = "/api/autenticacion/sesion/renovar";

    private final RenovarSesionHandler renovarSesionHandler;
    private final Clock reloj;

    public RenovarSesionController(RenovarSesionHandler renovarSesionHandler, Clock reloj) {
        this.renovarSesionHandler = renovarSesionHandler;
        this.reloj = reloj;
    }

    @PostMapping
    public RespuestaDeSesion renovarSesion(@RequestBody RenovarSesionCommand command) {
        // El rechazo se lanza acá, con la transacción ya confirmada, para que el cierre por reutilización quede guardado.
        return renovarSesionHandler.renovarSesion(command)
                .map(credenciales -> RespuestaDeSesion.de(credenciales, reloj))
                .orElseThrow(SesionNoVigenteException::new);
    }
}
