package com.mueve.app.autenticacion.usuario.command.registrarclientecongoogle;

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
@RequestMapping(RegistrarClienteConGoogleController.RUTA)
public class RegistrarClienteConGoogleController {

    public static final String RUTA = "/api/autenticacion/registro/cliente";

    private final RegistrarClienteConGoogleHandler registrarClienteConGoogleHandler;

    public RegistrarClienteConGoogleController(RegistrarClienteConGoogleHandler registrarClienteConGoogleHandler) {
        this.registrarClienteConGoogleHandler = registrarClienteConGoogleHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteRegistrado registrarClienteConGoogle(@RequestBody RegistrarClienteConGoogleCommand command) {
        UsuarioId usuarioRegistrado = registrarClienteConGoogleHandler.registrarClienteConGoogle(command);
        return new ClienteRegistrado(usuarioRegistrado.valor());
    }

    /** Respuesta del registro: el identificador de la persona registrada. */
    public record ClienteRegistrado(UUID usuarioId) {
    }
}
