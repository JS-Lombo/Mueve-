package com.mueve.app.conductor.conductor.command.verificardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.evento.DocumentoDeConductorPresentado;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Adaptador de entrada por eventos: verifica cada documento apenas se presenta, en segundo plano y cuando la
 * presentación ya quedó confirmada, para no hacer esperar al conductor.
 */
@Component
public class VerificarDocumentoListener {

    private final VerificarDocumentoHandler verificarDocumentoHandler;

    public VerificarDocumentoListener(VerificarDocumentoHandler verificarDocumentoHandler) {
        this.verificarDocumentoHandler = verificarDocumentoHandler;
    }

    @Async
    @TransactionalEventListener
    public void alPresentarDocumento(DocumentoDeConductorPresentado presentado) {
        verificarDocumentoHandler.verificarDocumento(new VerificarDocumentoCommand(presentado.conductorId(),
                presentado.tipo(), presentado.presentacionId()));
    }
}
