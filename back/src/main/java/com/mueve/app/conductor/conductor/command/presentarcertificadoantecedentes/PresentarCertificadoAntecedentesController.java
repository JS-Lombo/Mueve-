package com.mueve.app.conductor.conductor.command.presentarcertificadoantecedentes;

import com.mueve.app.conductor.conductor.command.shared.infrastructure.web.DocumentoPresentado;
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
import java.util.UUID;

/**
 * Adaptador de entrada HTTP para presentar el certificado de antecedentes penales ({@code multipart/form-data}).
 */
@RestController
@RequestMapping(PresentarCertificadoAntecedentesController.RUTA)
public class PresentarCertificadoAntecedentesController {

    public static final String RUTA = "/api/conductor/documentacion/antecedentes";

    private final PresentarCertificadoAntecedentesHandler presentarCertificadoAntecedentesHandler;

    public PresentarCertificadoAntecedentesController(
            PresentarCertificadoAntecedentesHandler presentarCertificadoAntecedentesHandler) {
        this.presentarCertificadoAntecedentesHandler = presentarCertificadoAntecedentesHandler;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoPresentado presentarCertificadoAntecedentes(
            Authentication persona, @RequestParam String numero,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate emision,
            @RequestPart MultipartFile certificado) throws IOException {
        return DocumentoPresentado.pendiente(presentarCertificadoAntecedentesHandler.presentarCertificadoAntecedentes(
                new PresentarCertificadoAntecedentesCommand(UUID.fromString(persona.getName()), numero, emision,
                        certificado.getBytes())));
    }
}
