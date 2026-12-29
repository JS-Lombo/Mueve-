package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor;
import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.TipoDeArchivo;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.DocumentoVerificable;
import com.mueve.app.conductor.shared.domain.revision.EstadoDeRevision;
import com.mueve.app.conductor.shared.domain.revision.HistorialDeDocumento;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.revision.Presentacion;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.ClaseLicencia;
import com.mueve.app.conductor.shared.domain.vo.CuilVO;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.conductor.shared.domain.vo.MotivoSuspensionVO;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.ANTECEDENTES;
import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.IDENTIDAD;
import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.LICENCIA;

/**
 * Traduce el modelo {@link Conductor} a/desde {@link ConductorEntity}.
 */
@Component
class ConductorMapper {

    private static final String SEPARADOR = ",";

    /** Los datos propios de cada tipo de documento, como se guardan. */
    private record Datos(String numero, String clases, LocalDate emision, LocalDate vencimiento) {
    }

    ConductorEntity aEntidad(Conductor conductor) {
        Set<DocumentoConductorEmbeddable> documentos = new HashSet<>();
        agregar(documentos, IDENTIDAD, conductor.getHistorialIdentidad(),
                identidad -> new Datos(identidad.getCuil().getValor(), null, null, null));
        agregar(documentos, LICENCIA, conductor.getHistorialLicencia(),
                licencia -> new Datos(licencia.getNumero(),
                        licencia.getClases().stream().map(Enum::name).collect(Collectors.joining(SEPARADOR)),
                        null, licencia.getFechaVencimiento()));
        agregar(documentos, ANTECEDENTES, conductor.getHistorialCertificadoAntecedentes(),
                certificado -> new Datos(certificado.getNumero(), null, certificado.getFechaEmision(), null));
        Set<ArchivoConductorEmbeddable> archivos = new HashSet<>();
        agregarArchivos(archivos, conductor.getHistorialIdentidad());
        agregarArchivos(archivos, conductor.getHistorialLicencia());
        agregarArchivos(archivos, conductor.getHistorialCertificadoAntecedentes());
        return new ConductorEntity(
                conductor.getId().valor(),
                conductor.getVersion(),
                conductor.getUsuarioId().valor(),
                conductor.getIdentidad().getDni().getValor(),
                conductor.getIdentidad().getCuil().getValor(),
                conductor.getLicencia().map(LicenciaConducirVO::getNumero).orElse(null),
                conductor.getEstado().name(),
                conductor.getMotivoSuspension().map(MotivoSuspensionVO::getValor).orElse(null),
                documentos,
                archivos);
    }

    Conductor aModelo(ConductorEntity entidad) {
        return Conductor.reconstituir(
                ConductorId.of(entidad.getId()),
                entidad.getVersion(),
                UsuarioId.of(entidad.getUsuarioId()),
                historial(entidad, IDENTIDAD, fila -> IdentidadVO.deCuil(CuilVO.of(fila.getNumero()))),
                historial(entidad, LICENCIA, fila -> LicenciaConducirVO.of(fila.getNumero(),
                        clases(fila.getClasesLicencia()), fila.getFechaVencimiento())),
                historial(entidad, ANTECEDENTES,
                        fila -> CertificadoAntecedentesVO.of(fila.getNumero(), fila.getFechaEmision())),
                EstadoConductor.valueOf(entidad.getEstado()),
                entidad.getMotivoSuspension() == null ? null : MotivoSuspensionVO.of(entidad.getMotivoSuspension()));
    }

    private static <T extends DocumentoVerificable> void agregar(Set<DocumentoConductorEmbeddable> documentos,
                                                                 TipoDocumentoConductor tipo,
                                                                 HistorialDeDocumento<T> historial,
                                                                 Function<T, Datos> aDatos) {
        List<Presentacion<T>> presentaciones = historial.getPresentaciones();
        for (int orden = 0; orden < presentaciones.size(); orden++) {
            Presentacion<T> presentacion = presentaciones.get(orden);
            Datos datos = aDatos.apply(presentacion.getDocumento());
            documentos.add(new DocumentoConductorEmbeddable(
                    presentacion.getId().valor(), tipo.name(), orden,
                    datos.numero(), datos.clases(), datos.emision(), datos.vencimiento(),
                    presentacion.getPresentadoEn(),
                    presentacion.getEstado().name(),
                    presentacion.getRevisadoPor().flatMap(Revisor::getPersona).map(UsuarioId::valor).orElse(null),
                    presentacion.getRevisadoPor().flatMap(Revisor::getVerificador).orElse(null),
                    presentacion.getRevisadoEn().orElse(null),
                    presentacion.getMotivoDeRechazo().map(motivo -> motivo.getCausa().name()).orElse(null),
                    presentacion.getMotivoDeRechazo().flatMap(MotivoDeRechazoVO::getDetalle).orElse(null)));
        }
    }

    private static void agregarArchivos(Set<ArchivoConductorEmbeddable> filas, HistorialDeDocumento<?> historial) {
        for (Presentacion<?> presentacion : historial.getPresentaciones()) {
            List<ArchivoDeDocumento> archivos = presentacion.getArchivos();
            for (int orden = 0; orden < archivos.size(); orden++) {
                ArchivoDeDocumento archivo = archivos.get(orden);
                filas.add(new ArchivoConductorEmbeddable(archivo.clave(), presentacion.getId().valor(), orden,
                        archivo.tipo().name(), archivo.tamano(), archivo.huella()));
            }
        }
    }

    private static List<ArchivoDeDocumento> archivosDe(ConductorEntity entidad, UUID presentacionId) {
        return entidad.getArchivos().stream()
                .filter(fila -> fila.getPresentacionId().equals(presentacionId))
                .sorted(Comparator.comparingInt(ArchivoConductorEmbeddable::getOrden))
                .map(fila -> new ArchivoDeDocumento(fila.getClave(), TipoDeArchivo.valueOf(fila.getTipo()),
                        fila.getTamano(), fila.getHuella()))
                .toList();
    }

    private static <T extends DocumentoVerificable> HistorialDeDocumento<T> historial(
            ConductorEntity entidad, TipoDocumentoConductor tipo, Function<DocumentoConductorEmbeddable, T> aDocumento) {
        return HistorialDeDocumento.reconstituir(entidad.getDocumentos().stream()
                .filter(fila -> fila.getTipo().equals(tipo.name()))
                .sorted(Comparator.comparingInt(DocumentoConductorEmbeddable::getOrden))
                .map(fila -> Presentacion.reconstituir(
                        PresentacionId.of(fila.getId()),
                        aDocumento.apply(fila),
                        archivosDe(entidad, fila.getId()),
                        fila.getPresentadoEn(),
                        EstadoDeRevision.valueOf(fila.getEstado()),
                        revisorDe(fila),
                        fila.getRevisadoEn(),
                        fila.getCausaRechazo() == null ? null
                                : MotivoDeRechazoVO.of(CausaDeRechazo.valueOf(fila.getCausaRechazo()),
                                        fila.getDetalleRechazo())))
                .toList());
    }

    private static Set<ClaseLicencia> clases(String nombres) {
        return Arrays.stream(nombres.split(SEPARADOR))
                .map(ClaseLicencia::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(ClaseLicencia.class)));
    }

    private static Revisor revisorDe(DocumentoConductorEmbeddable fila) {
        if (fila.getRevisadoEn() == null) {
            return null;
        }
        return Revisor.reconstituir(fila.getRevisadoPor() == null ? null : UsuarioId.of(fila.getRevisadoPor()),
                fila.getVerificadoPor());
    }
}
