package com.mueve.app.autenticacion.usuario.command.registrarcuentadecliente;

import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Adaptador de entrada HTTP del registro de clientes con Google. Lo llama la app de clientes; es público
 * (todavía no hay sesión) y el rol CLIENTE lo asigna el servidor.
 */
@RestController
@RequestMapping(RegistrarCuentaDeClienteController.RUTA)
public class RegistrarCuentaDeClienteController {

    public static final String RUTA = "/api/autenticacion/registro/cliente";

    private final RegistrarCuentaDeClienteHandler registrarCuentaDeClienteHandler;

    public RegistrarCuentaDeClienteController(RegistrarCuentaDeClienteHandler registrarCuentaDeClienteHandler) {
        this.registrarCuentaDeClienteHandler = registrarCuentaDeClienteHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CuentaDeClienteRegistrada registrarCuentaDeCliente(@RequestBody RegistrarCuentaDeClienteCommand command) {
        UsuarioId usuarioRegistrado = registrarCuentaDeClienteHandler.registrarCuentaDeCliente(command);
        return new CuentaDeClienteRegistrada(usuarioRegistrado.valor());
    }

    /** Respuesta del registro: el identificador de la persona registrada. */
    public record CuentaDeClienteRegistrada(UUID usuarioId) {
    }
}
