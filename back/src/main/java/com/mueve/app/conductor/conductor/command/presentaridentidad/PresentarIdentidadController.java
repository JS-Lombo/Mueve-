package com.mueve.app.conductor.conductor.command.presentaridentidad;

import com.mueve.app.conductor.conductor.command.shared.infrastructure.web.DocumentoPresentado;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * Adaptador de entrada HTTP para presentar el DNI y el CUIL ({@code multipart/form-data}).
 */
@RestController
@RequestMapping(PresentarIdentidadController.RUTA)
public class PresentarIdentidadController {

    public static final String RUTA = "/api/conductor/documentacion/identidad";

    private final PresentarIdentidadHandler presentarIdentidadHandler;

    public PresentarIdentidadController(PresentarIdentidadHandler presentarIdentidadHandler) {
        this.presentarIdentidadHandler = presentarIdentidadHandler;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoPresentado presentarIdentidad(Authentication persona, @RequestParam String dni,
                                                  @RequestParam String cuil, @RequestPart MultipartFile frente,
                                                  @RequestPart MultipartFile dorso) throws IOException {
        return DocumentoPresentado.pendiente(presentarIdentidadHandler.presentarIdentidad(new PresentarIdentidadCommand(
                UUID.fromString(persona.getName()), dni, cuil, frente.getBytes(), dorso.getBytes())));
    }
}
