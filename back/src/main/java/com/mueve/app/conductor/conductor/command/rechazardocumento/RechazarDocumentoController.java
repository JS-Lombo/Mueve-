package com.mueve.app.conductor.conductor.command.rechazardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Adaptador de entrada HTTP para rechazar un documento del conductor.
 */
@RestController
@RequestMapping(RechazarDocumentoController.RUTA)
public class RechazarDocumentoController {

    public static final String RUTA =
            "/api/revision/conductores/{conductorId}/documentos/{tipo}/presentaciones/{presentacionId}/rechazo";

    private final RechazarDocumentoHandler rechazarDocumentoHandler;

    public RechazarDocumentoController(RechazarDocumentoHandler rechazarDocumentoHandler) {
        this.rechazarDocumentoHandler = rechazarDocumentoHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rechazarDocumento(Authentication revisor, @PathVariable UUID conductorId,
                                  @PathVariable TipoDocumentoConductor tipo, @PathVariable UUID presentacionId,
                                  @RequestBody MotivoDelRevisor motivo) {
        rechazarDocumentoHandler.rechazarDocumento(new RechazarDocumentoCommand(conductorId, tipo, presentacionId,
                UUID.fromString(revisor.getName()), motivo.causa(), motivo.detalle()));
    }

    /** Cuerpo de la solicitud. */
    public record MotivoDelRevisor(CausaDeRechazo causa, String detalle) {
    }
}
