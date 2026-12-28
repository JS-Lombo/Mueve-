package com.mueve.app.conductor.conductor.command.presentaridentidad;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.DniDeConductorYaRegistradoException;
import com.mueve.app.conductor.shared.domain.archivo.AlmacenDeArchivos;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoRecibido;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.vo.CuilVO;
import com.mueve.app.conductor.shared.domain.vo.DniVO;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * Caso de uso: el conductor presenta su identidad (DNI y CUIL). Es el primer documento: si todavía no era conductor,
 * lo registra. Mientras no esté aprobada puede volver a presentarla para corregirla.
 */
@Service
public class PresentarIdentidadHandler {

    private final ConductorRepositorio conductorRepositorio;
    private final AlmacenDeArchivos almacenDeArchivos;
    private final Clock reloj;

    public PresentarIdentidadHandler(ConductorRepositorio conductorRepositorio, AlmacenDeArchivos almacenDeArchivos,
                                     Clock reloj) {
        this.conductorRepositorio = conductorRepositorio;
        this.almacenDeArchivos = almacenDeArchivos;
        this.reloj = reloj;
    }

    /**
     * @throws DniDeConductorYaRegistradoException si otro conductor ya presentó ese DNI
     */
    @TransaccionEscritura
    public PresentacionId presentarIdentidad(PresentarIdentidadCommand command) {
        UsuarioId usuarioId = UsuarioId.of(command.usuarioId());
        IdentidadVO identidad = IdentidadVO.of(DniVO.of(command.dni()), CuilVO.of(command.cuil()));
        ArchivoRecibido frente = ArchivoRecibido.of("frente", command.frente());
        ArchivoRecibido dorso = ArchivoRecibido.of("dorso", command.dorso());
        List<ArchivoDeDocumento> fotos = List.of(frente.getReferencia(), dorso.getReferencia());

        Optional<Conductor> yaRegistrado = conductorRepositorio.buscarPorUsuarioId(usuarioId);
        exigirDniLibre(identidad.getDni(), yaRegistrado);
        List<ArchivoDeDocumento> reemplazados = yaRegistrado
                .map(conductor -> conductor.getHistorialIdentidad().archivosPorReemplazar())
                .orElse(List.of());
        yaRegistrado.ifPresent(conductor -> conductor.presentarIdentidad(identidad, fotos, reloj));
        Conductor conductor = yaRegistrado
                .orElseGet(() -> Conductor.registrar(ConductorId.nuevo(), usuarioId, identidad, fotos, reloj));

        conductorRepositorio.guardar(conductor);
        almacenDeArchivos.guardar(frente);
        almacenDeArchivos.guardar(dorso);
        reemplazados.forEach(almacenDeArchivos::descartar);
        return conductor.getHistorialIdentidad().ultima().orElseThrow().getId();
    }

    private void exigirDniLibre(DniVO dni, Optional<Conductor> yaRegistrado) {
        boolean esElPropio = yaRegistrado.filter(conductor -> conductor.getIdentidad().getDni().equals(dni)).isPresent();
        if (!esElPropio && conductorRepositorio.existeConDni(dni)) {
            throw new DniDeConductorYaRegistradoException();
        }
    }
}
