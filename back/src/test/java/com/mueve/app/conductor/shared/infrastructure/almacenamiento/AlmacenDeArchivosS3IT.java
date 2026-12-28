package com.mueve.app.conductor.shared.infrastructure.almacenamiento;

import com.mueve.app.conductor.shared.domain.archivo.AlmacenDeArchivos;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoRecibido;
import com.mueve.app.shared.infrastructure.persistence.escritura.PersistenciaEscrituraConfig;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AlmacenDeArchivosS3IT extends PruebaIntegracion {

    @Autowired
    private AlmacenDeArchivos almacen;

    @Autowired
    private S3Client clienteS3;

    @Autowired
    private PropiedadesAlmacen propiedades;

    @Autowired
    @Qualifier(PersistenciaEscrituraConfig.TRANSACTION_MANAGER)
    private PlatformTransactionManager transacciones;

    private TransactionTemplate enTransaccion;
    private final ArchivoRecibido archivo = ArchivoRecibido.of("archivo", ArchivoMadre.unPdf());

    @BeforeEach
    void prepararTransaccion() {
        enTransaccion = new TransactionTemplate(transacciones);
    }

    private ResponseBytes<GetObjectResponse> guardado() {
        return clienteS3.getObjectAsBytes(solicitud -> solicitud.bucket(propiedades.bucket())
                .key(archivo.getReferencia().clave()));
    }

    @Test
    void debeGuardarElContenidoConSuTipo() {
        enTransaccion.executeWithoutResult(estado -> almacen.guardar(archivo));

        assertThat(guardado().asByteArray()).isEqualTo(archivo.getContenido());
        assertThat(guardado().response().contentType()).isEqualTo("application/pdf");
    }

    @Test
    void siLaOperacionSeDeshaceNoQuedaElArchivo() {
        enTransaccion.executeWithoutResult(estado -> {
            almacen.guardar(archivo);
            estado.setRollbackOnly();
        });

        assertThatThrownBy(this::guardado).isInstanceOf(NoSuchKeyException.class);
    }

    @Test
    void loDescartadoSeBorraSoloSiLaOperacionSeConfirma() {
        almacen.guardar(archivo);

        enTransaccion.executeWithoutResult(estado -> {
            almacen.descartar(archivo.getReferencia());
            estado.setRollbackOnly();
        });
        assertThat(guardado().asByteArray()).isNotEmpty();

        enTransaccion.executeWithoutResult(estado -> almacen.descartar(archivo.getReferencia()));
        assertThatThrownBy(this::guardado).isInstanceOf(NoSuchKeyException.class);
    }
}
