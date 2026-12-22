package com.mueve.app.autenticacion.sesion.command.iniciarsesioncongoogle;

import com.mueve.app.autenticacion.sesion.command.shared.infrastructure.web.RespuestaDeSesion;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;

/**
 * Adaptador de entrada HTTP del inicio de sesión con Google. Lo usan las dos apps; es público (todavía no hay
 * sesión).
 */
@RestController
@RequestMapping(IniciarSesionConGoogleController.RUTA)
public class IniciarSesionConGoogleController {

    public static final String RUTA = "/api/autenticacion/sesion/google";

    private final IniciarSesionConGoogleHandler iniciarSesionConGoogleHandler;
    private final Clock reloj;

    public IniciarSesionConGoogleController(IniciarSesionConGoogleHandler iniciarSesionConGoogleHandler,
                                            Clock reloj) {
        this.iniciarSesionConGoogleHandler = iniciarSesionConGoogleHandler;
        this.reloj = reloj;
    }

    @PostMapping
    public RespuestaDeSesion iniciarSesionConGoogle(@RequestBody IniciarSesionConGoogleCommand command) {
        return RespuestaDeSesion.de(iniciarSesionConGoogleHandler.iniciarSesionConGoogle(command), reloj);
    }
}
