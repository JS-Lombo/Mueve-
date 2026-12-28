package com.mueve.app.conductor.conductor.command.presentarcertificadoantecedentes;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorNoRegistradoException;
import com.mueve.app.conductor.shared.domain.archivo.AlmacenDeArchivos;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoRecibido;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

/**
 * Caso de uso: el conductor presenta su certificado de antecedentes penales, por primera vez o para renovarlo. Exige
 * el PDF original y no una foto, para que el revisor pueda comprobar que es auténtico.
 */
@Service
public class PresentarCertificadoAntecedentesHandler {

    private final ConductorRepositorio conductorRepositorio;
    private final AlmacenDeArchivos almacenDeArchivos;
    private final Clock reloj;

    public PresentarCertificadoAntecedentesHandler(ConductorRepositorio conductorRepositorio,
                                                   AlmacenDeArchivos almacenDeArchivos, Clock reloj) {
        this.conductorRepositorio = conductorRepositorio;
        this.almacenDeArchivos = almacenDeArchivos;
        this.reloj = reloj;
    }

    /**
     * @throws ConductorNoRegistradoException si todavía no presentó su identidad
     */
    @TransaccionEscritura
    public PresentacionId presentarCertificadoAntecedentes(PresentarCertificadoAntecedentesCommand command) {
        CertificadoAntecedentesVO certificado =
                CertificadoAntecedentesVO.of(command.numero(), command.emision(), reloj);
        ArchivoRecibido pdf = ArchivoRecibido.pdf("certificado", command.certificado());

        Conductor conductor = conductorRepositorio.buscarPorUsuarioId(UsuarioId.of(command.usuarioId()))
                .orElseThrow(ConductorNoRegistradoException::new);
        List<ArchivoDeDocumento> reemplazados = conductor.getHistorialCertificadoAntecedentes().archivosPorReemplazar();
        conductor.presentarCertificadoAntecedentes(certificado, List.of(pdf.getReferencia()), reloj);

        conductorRepositorio.guardar(conductor);
        almacenDeArchivos.guardar(pdf);
        reemplazados.forEach(almacenDeArchivos::descartar);
        return conductor.getHistorialCertificadoAntecedentes().ultima().orElseThrow().getId();
    }
}
