package com.mueve.app.conductor.conductor.command.aprobardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Adaptador de entrada HTTP para aprobar un documento del conductor.
 */
@RestController
@RequestMapping(AprobarDocumentoController.RUTA)
public class AprobarDocumentoController {

    public static final String RUTA =
            "/api/revision/conductores/{conductorId}/documentos/{tipo}/presentaciones/{presentacionId}/aprobacion";

    private final AprobarDocumentoHandler aprobarDocumentoHandler;

    public AprobarDocumentoController(AprobarDocumentoHandler aprobarDocumentoHandler) {
        this.aprobarDocumentoHandler = aprobarDocumentoHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void aprobarDocumento(Authentication revisor, @PathVariable UUID conductorId,
                                 @PathVariable TipoDocumentoConductor tipo, @PathVariable UUID presentacionId) {
        aprobarDocumentoHandler.aprobarDocumento(new AprobarDocumentoCommand(conductorId, tipo, presentacionId,
                UUID.fromString(revisor.getName())));
    }
}
