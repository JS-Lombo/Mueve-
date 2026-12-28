package com.mueve.app.conductor.conductor.command.presentarlicencia;

import com.mueve.app.conductor.conductor.command.shared.infrastructure.web.DocumentoPresentado;
import com.mueve.app.conductor.shared.domain.vo.ClaseLicencia;
import org.springframework.format.annotation.DateTimeFormat;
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
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/**
 * Adaptador de entrada HTTP para presentar la licencia de conducir ({@code multipart/form-data}).
 */
@RestController
@RequestMapping(PresentarLicenciaController.RUTA)
public class PresentarLicenciaController {

    public static final String RUTA = "/api/conductor/documentacion/licencia";

    private final PresentarLicenciaHandler presentarLicenciaHandler;

    public PresentarLicenciaController(PresentarLicenciaHandler presentarLicenciaHandler) {
        this.presentarLicenciaHandler = presentarLicenciaHandler;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoPresentado presentarLicencia(
            Authentication persona, @RequestParam String numero, @RequestParam Set<ClaseLicencia> clases,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vencimiento,
            @RequestPart MultipartFile frente, @RequestPart MultipartFile dorso) throws IOException {
        return DocumentoPresentado.pendiente(presentarLicenciaHandler.presentarLicencia(new PresentarLicenciaCommand(
                UUID.fromString(persona.getName()), numero, clases, vencimiento, frente.getBytes(), dorso.getBytes())));
    }
}
