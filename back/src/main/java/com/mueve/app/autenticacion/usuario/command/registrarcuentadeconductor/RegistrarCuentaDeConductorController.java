package com.mueve.app.autenticacion.usuario.command.registrarcuentadeconductor;

import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Adaptador de entrada HTTP del registro de conductores con Google. Lo llama la app de conductores; es público
 * (todavía no hay sesión) y el rol CONDUCTOR lo asigna el servidor.
 */
@RestController
@RequestMapping(RegistrarCuentaDeConductorController.RUTA)
public class RegistrarCuentaDeConductorController {

    public static final String RUTA = "/api/autenticacion/registro/conductor";

    private final RegistrarCuentaDeConductorHandler registrarCuentaDeConductorHandler;

    public RegistrarCuentaDeConductorController(RegistrarCuentaDeConductorHandler registrarCuentaDeConductorHandler) {
        this.registrarCuentaDeConductorHandler = registrarCuentaDeConductorHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CuentaDeConductorRegistrada registrarCuentaDeConductor(@RequestBody RegistrarCuentaDeConductorCommand command) {
        UsuarioId usuarioRegistrado = registrarCuentaDeConductorHandler.registrarCuentaDeConductor(command);
        return new CuentaDeConductorRegistrada(usuarioRegistrado.valor());
    }

    /** Respuesta del registro: el identificador de la persona registrada. */
    public record CuentaDeConductorRegistrada(UUID usuarioId) {
    }
}
