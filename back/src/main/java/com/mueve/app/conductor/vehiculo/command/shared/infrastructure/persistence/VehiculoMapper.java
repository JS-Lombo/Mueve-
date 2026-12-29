package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.DocumentoVerificable;
import com.mueve.app.conductor.shared.domain.revision.EstadoDeRevision;
import com.mueve.app.conductor.shared.domain.revision.HistorialDeDocumento;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.revision.Presentacion;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.CaracteristicasVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.CedulaVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.PatenteVO;
import com.mueve.app.conductor.shared.domain.vo.RevisionTecnicaVO;
import com.mueve.app.conductor.shared.domain.vo.SeguroObligatorioVO;
import com.mueve.app.conductor.shared.domain.vo.TipoRevisionTecnica;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.Vehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoId;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import static com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo.CEDULA;
import static com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo.REVISION_TECNICA;
import static com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo.SEGURO;

/**
 * Traduce el modelo {@link Vehiculo} a/desde {@link VehiculoEntity}.
 */
@Component
class VehiculoMapper {

    /** Los datos propios de cada tipo de documento, como se guardan. */
    private record Datos(String numero, String aseguradora, String tipoRevision, Boolean esTitular,
                         LocalDate vencimiento) {
    }

    VehiculoEntity aEntidad(Vehiculo vehiculo) {
        CaracteristicasVehiculoVO caracteristicas = vehiculo.getCaracteristicas();
        Set<DocumentoVehiculoEmbeddable> documentos = new HashSet<>();
        agregar(documentos, SEGURO, vehiculo.getHistorialSeguro(),
                seguro -> new Datos(seguro.getNumeroPoliza(), seguro.getAseguradora(), null, null,
                        seguro.getFechaVencimiento()));
        agregar(documentos, REVISION_TECNICA, vehiculo.getHistorialRevisionTecnica(),
                revision -> new Datos(null, null, revision.getTipo().name(), null, revision.getFechaVencimiento()));
        agregar(documentos, CEDULA, vehiculo.getHistorialCedula(),
                cedula -> new Datos(cedula.getNumero(), null, null, cedula.conductorEsTitular(), null));
        return new VehiculoEntity(
                vehiculo.getId().valor(),
                vehiculo.getVersion(),
                vehiculo.getConductorId().valor(),
                vehiculo.getPatente().getValor(),
                vehiculo.getTipo().name(),
                caracteristicas.getMarca(),
                caracteristicas.getLinea(),
                caracteristicas.getColor(),
                caracteristicas.getAnioModelo(),
                caracteristicas.getCapacidadCargaKg(),
                documentos);
    }

    Vehiculo aModelo(VehiculoEntity entidad) {
        return Vehiculo.reconstituir(
                VehiculoId.of(entidad.getId()),
                entidad.getVersion(),
                ConductorId.of(entidad.getConductorId()),
                PatenteVO.of(entidad.getPatente()),
                TipoVehiculo.valueOf(entidad.getTipo()),
                CaracteristicasVehiculoVO.of(entidad.getMarca(), entidad.getLinea(), entidad.getColor(),
                        entidad.getAnioModelo(), entidad.getCapacidadCargaKg()),
                historial(entidad, SEGURO, fila -> SeguroObligatorioVO.of(fila.getAseguradora(), fila.getNumero(),
                        fila.getFechaVencimiento())),
                historial(entidad, REVISION_TECNICA, fila -> RevisionTecnicaVO.of(
                        TipoRevisionTecnica.valueOf(fila.getTipoRevisionTecnica()), fila.getFechaVencimiento())),
                historial(entidad, CEDULA, fila -> CedulaVehiculoVO.of(fila.getNumero(), fila.getConductorEsTitular())));
    }

    private static <T extends DocumentoVerificable> void agregar(Set<DocumentoVehiculoEmbeddable> documentos,
                                                                 TipoDocumentoVehiculo tipo,
                                                                 HistorialDeDocumento<T> historial,
                                                                 Function<T, Datos> aDatos) {
        List<Presentacion<T>> presentaciones = historial.getPresentaciones();
        for (int orden = 0; orden < presentaciones.size(); orden++) {
            Presentacion<T> presentacion = presentaciones.get(orden);
            Datos datos = aDatos.apply(presentacion.getDocumento());
            documentos.add(new DocumentoVehiculoEmbeddable(
                    presentacion.getId().valor(), tipo.name(), orden,
                    datos.numero(), datos.aseguradora(), datos.tipoRevision(), datos.esTitular(), datos.vencimiento(),
                    presentacion.getPresentadoEn(),
                    presentacion.getEstado().name(),
                    presentacion.getRevisadoPor().flatMap(Revisor::getPersona).map(UsuarioId::valor).orElse(null),
                    presentacion.getRevisadoPor().flatMap(Revisor::getVerificador).orElse(null),
                    presentacion.getRevisadoEn().orElse(null),
                    presentacion.getMotivoDeRechazo().map(motivo -> motivo.getCausa().name()).orElse(null),
                    presentacion.getMotivoDeRechazo().flatMap(MotivoDeRechazoVO::getDetalle).orElse(null)));
        }
    }

    private static <T extends DocumentoVerificable> HistorialDeDocumento<T> historial(
            VehiculoEntity entidad, TipoDocumentoVehiculo tipo, Function<DocumentoVehiculoEmbeddable, T> aDocumento) {
        return HistorialDeDocumento.reconstituir(entidad.getDocumentos().stream()
                .filter(fila -> fila.getTipo().equals(tipo.name()))
                .sorted(Comparator.comparingInt(DocumentoVehiculoEmbeddable::getOrden))
                .map(fila -> Presentacion.reconstituir(
                        PresentacionId.of(fila.getId()),
                        aDocumento.apply(fila),
                        List.of(),
                        fila.getPresentadoEn(),
                        EstadoDeRevision.valueOf(fila.getEstado()),
                        revisorDe(fila),
                        fila.getRevisadoEn(),
                        fila.getCausaRechazo() == null ? null
                                : MotivoDeRechazoVO.of(CausaDeRechazo.valueOf(fila.getCausaRechazo()),
                                        fila.getDetalleRechazo())))
                .toList());
    }

    private static Revisor revisorDe(DocumentoVehiculoEmbeddable fila) {
        if (fila.getRevisadoEn() == null) {
            return null;
        }
        return Revisor.reconstituir(fila.getRevisadoPor() == null ? null : UsuarioId.of(fila.getRevisadoPor()),
                fila.getVerificadoPor());
    }
}
