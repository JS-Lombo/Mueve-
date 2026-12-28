package com.mueve.app.conductor.shared.domain.archivo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArchivoRecibidoTest {

    @Test
    void reconoceElFormatoPorSuContenido() {
        byte[] contenido = ArchivoMadre.unPdf();
        ArchivoDeDocumento pdf = ArchivoRecibido.of("archivo", contenido).getReferencia();

        assertThat(pdf.tipo()).isEqualTo(TipoDeArchivo.PDF);
        assertThat(pdf.tamano()).isEqualTo(contenido.length);
        assertThat(pdf.huella()).hasSize(64);
        assertThat(pdf.clave()).startsWith("documentos/").endsWith(".pdf");
        assertThat(ArchivoRecibido.of("archivo", ArchivoMadre.unaFoto()).getReferencia().tipo())
                .isEqualTo(TipoDeArchivo.JPEG);
    }

    @Test
    void elMismoContenidoTieneLaMismaHuellaPeroOtraClave() {
        byte[] foto = ArchivoMadre.unaFoto();
        ArchivoDeDocumento uno = ArchivoRecibido.of("frente", foto).getReferencia();
        ArchivoDeDocumento otro = ArchivoRecibido.of("frente", foto).getReferencia();

        assertThat(uno.huella()).isEqualTo(otro.huella());
        assertThat(uno.clave()).isNotEqualTo(otro.clave());
    }

    @Test
    void rechazaLoQueNoEsUnPdfNiUnaImagen() {
        byte[] ejecutable = "MZ esto no es una foto".getBytes(StandardCharsets.US_ASCII);

        assertThatThrownBy(() -> ArchivoRecibido.of("dorso", ejecutable))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("dorso");
    }

    @Test
    void rechazaUnArchivoVacioODemasiadoGrande() {
        byte[] enorme = Arrays.copyOf(ArchivoMadre.unPdf(), ArchivoRecibido.TAMANO_MAXIMO + 1);

        assertThatThrownBy(() -> ArchivoRecibido.of("frente", null)).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> ArchivoRecibido.of("frente", new byte[0])).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> ArchivoRecibido.of("frente", enorme)).isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void cuandoSeExigeElPdfOriginalNoAceptaUnaFoto() {
        assertThat(ArchivoRecibido.pdf("certificado", ArchivoMadre.unPdf()).getReferencia().tipo())
                .isEqualTo(TipoDeArchivo.PDF);
        assertThatThrownBy(() -> ArchivoRecibido.pdf("certificado", ArchivoMadre.unaFoto()))
                .isInstanceOf(ValorInvalidoException.class);
    }
}
