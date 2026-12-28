package com.mueve.app.conductor.conductor.command.presentarlicencia;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorNoRegistradoException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.LicenciaYaRegistradaException;
import com.mueve.app.conductor.shared.domain.archivo.AlmacenDeArchivos;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoRecibido;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

/**
 * Caso de uso: el conductor presenta su licencia de conducir, por primera vez o para renovarla. La que ya tenía
 * aprobada vale hasta que se apruebe la nueva.
 */
@Service
public class PresentarLicenciaHandler {

    private final ConductorRepositorio conductorRepositorio;
    private final AlmacenDeArchivos almacenDeArchivos;
    private final Clock reloj;

    public PresentarLicenciaHandler(ConductorRepositorio conductorRepositorio, AlmacenDeArchivos almacenDeArchivos,
                                    Clock reloj) {
        this.conductorRepositorio = conductorRepositorio;
        this.almacenDeArchivos = almacenDeArchivos;
        this.reloj = reloj;
    }

    /**
     * @throws ConductorNoRegistradoException si todavía no presentó su identidad
     * @throws LicenciaYaRegistradaException  si otro conductor ya presentó esa licencia
     */
    @TransaccionEscritura
    public PresentacionId presentarLicencia(PresentarLicenciaCommand command) {
        LicenciaConducirVO licencia = LicenciaConducirVO.of(command.numero(), command.clases(), command.vencimiento());
        ArchivoRecibido frente = ArchivoRecibido.of("frente", command.frente());
        ArchivoRecibido dorso = ArchivoRecibido.of("dorso", command.dorso());

        Conductor conductor = conductorRepositorio.buscarPorUsuarioId(UsuarioId.of(command.usuarioId()))
                .orElseThrow(ConductorNoRegistradoException::new);
        exigirLicenciaLibre(licencia, conductor);
        List<ArchivoDeDocumento> reemplazados = conductor.getHistorialLicencia().archivosPorReemplazar();
        conductor.presentarLicencia(licencia, List.of(frente.getReferencia(), dorso.getReferencia()), reloj);

        conductorRepositorio.guardar(conductor);
        almacenDeArchivos.guardar(frente);
        almacenDeArchivos.guardar(dorso);
        reemplazados.forEach(almacenDeArchivos::descartar);
        return conductor.getHistorialLicencia().ultima().orElseThrow().getId();
    }

    private void exigirLicenciaLibre(LicenciaConducirVO licencia, Conductor conductor) {
        boolean esLaPropia = conductor.getLicencia()
                .filter(actual -> actual.getNumero().equals(licencia.getNumero()))
                .isPresent();
        if (!esLaPropia && conductorRepositorio.existeConNumeroDeLicencia(licencia.getNumero())) {
            throw new LicenciaYaRegistradaException();
        }
    }
}
