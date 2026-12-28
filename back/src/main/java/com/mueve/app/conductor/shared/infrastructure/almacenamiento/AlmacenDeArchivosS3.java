package com.mueve.app.conductor.shared.infrastructure.almacenamiento;

import com.mueve.app.conductor.shared.domain.archivo.AlmacenDeArchivos;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoRecibido;
import com.mueve.app.conductor.shared.domain.exception.AlmacenDeArchivosNoDisponibleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * Adaptador de salida: guarda los archivos en un bucket privado compatible con S3.
 *
 * <p>S3 no participa de la transacción de la base, así que la sigue: borra lo guardado si la transacción se deshace y
 * espera a que se confirme para borrar lo descartado.
 */
@Component
public class AlmacenDeArchivosS3 implements AlmacenDeArchivos {

    private static final Logger log = LoggerFactory.getLogger(AlmacenDeArchivosS3.class);

    private final S3Client clienteS3;
    private final String bucket;

    public AlmacenDeArchivosS3(S3Client clienteS3, PropiedadesAlmacen propiedades) {
        this.clienteS3 = clienteS3;
        this.bucket = propiedades.bucket();
    }

    @Override
    public void guardar(ArchivoRecibido archivo) {
        ArchivoDeDocumento referencia = archivo.getReferencia();
        alTerminarLaTransaccion(TransactionSynchronization.STATUS_ROLLED_BACK, referencia.clave());
        try {
            clienteS3.putObject(solicitud -> solicitud.bucket(bucket).key(referencia.clave())
                            .contentType(referencia.tipo().getTipoDeContenido()),
                    RequestBody.fromBytes(archivo.getContenido()));
        } catch (SdkException falla) {
            throw new AlmacenDeArchivosNoDisponibleException(falla);
        }
    }

    @Override
    public void descartar(ArchivoDeDocumento archivo) {
        if (!alTerminarLaTransaccion(TransactionSynchronization.STATUS_COMMITTED, archivo.clave())) {
            borrar(archivo.clave());
        }
    }

    /** Programa el borrado para cuando la transacción termine en ese estado. Devuelve false si no hay transacción. */
    private boolean alTerminarLaTransaccion(int estadoEsperado, String clave) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return false;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int estado) {
                if (estado == estadoEsperado) {
                    borrar(clave);
                }
            }
        });
        return true;
    }

    /** La operación ya terminó: si falla el borrado no se la puede deshacer, queda en el log para borrarlo a mano. */
    private void borrar(String clave) {
        try {
            clienteS3.deleteObject(solicitud -> solicitud.bucket(bucket).key(clave));
        } catch (SdkException falla) {
            log.error("No se pudo borrar el archivo {} del almacén", clave, falla);
        }
    }
}
