package com.mueve.app.autenticacion.sesion.command.cerrarsesion;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador de entrada HTTP del cierre de sesión. Es público: la sesión se identifica con el refresh token, así
 * la app puede cerrarla aunque el token de acceso ya haya vencido.
 */
@RestController
@RequestMapping(CerrarSesionController.RUTA)
public class CerrarSesionController {

    public static final String RUTA = "/api/autenticacion/sesion/cerrar";

    private final CerrarSesionHandler cerrarSesionHandler;

    public CerrarSesionController(CerrarSesionHandler cerrarSesionHandler) {
        this.cerrarSesionHandler = cerrarSesionHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cerrarSesion(@RequestBody CerrarSesionCommand command) {
        cerrarSesionHandler.cerrarSesion(command);
    }
}
