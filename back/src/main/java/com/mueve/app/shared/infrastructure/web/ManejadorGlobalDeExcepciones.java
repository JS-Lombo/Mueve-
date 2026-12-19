package com.mueve.app.shared.infrastructure.web;

import com.mueve.app.shared.domain.errorcode.ComunErrorCode;
import com.mueve.app.shared.domain.errorcode.ErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Traduce las excepciones a respuestas RFC 9457 ({@code application/problem+json}) con el
 * {@link ErrorCode} en la propiedad {@value #PROPIEDAD_CODIGO}:
 *
 * <pre>{@code
 * { "status": 409, "title": "...", "detail": "...", "codigo": "CORREO_ELECTRONICO_YA_REGISTRADO" }
 * }</pre>
 *
 * <ul>
 *   <li>{@link DomainException}: el estado y el código salen de su {@link ErrorCode}.</li>
 *   <li>Errores propios de Spring MVC (JSON mal formado, ruta inexistente…): los resuelve
 *       {@link ResponseEntityExceptionHandler} y aquí se les agrega el código.</li>
 *   <li>Cualquier otra excepción: {@link ComunErrorCode#ERROR_INTERNO}, sin exponer el detalle.</li>
 * </ul>
 */
@RestControllerAdvice
public class ManejadorGlobalDeExcepciones extends ResponseEntityExceptionHandler {

    public static final String PROPIEDAD_CODIGO = "codigo";
    public static final String PROPIEDAD_CAMPO = "campo";

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalDeExcepciones.class);

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ProblemDetail> manejarExcepcionDeDominio(DomainException excepcion) {
        ErrorCode codigo = excepcion.getCodigo();
        if (codigo.getEstadoHttp() >= 500) {
            log.error("Error {}: {}", codigo, excepcion.getMessage(), excepcion);
        }
        ProblemDetail problema = problemaCon(codigo, excepcion.getMessage());
        if (excepcion instanceof ValorInvalidoException valorInvalido) {
            problema.setProperty(PROPIEDAD_CAMPO, valorInvalido.getCampo());
        }
        return ResponseEntity.status(codigo.getEstadoHttp()).body(problema);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> manejarErrorInesperado(Exception excepcion) {
        log.error("Error inesperado", excepcion);
        ErrorCode codigo = ComunErrorCode.ERROR_INTERNO;
        return ResponseEntity.status(codigo.getEstadoHttp()).body(problemaCon(codigo, codigo.getDescripcion()));
    }

    /** Errores de Spring MVC: conserva su estado y agrega el código (y el campo, si es de validación). */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception excepcion, Object cuerpo, HttpHeaders cabeceras,
                                                             HttpStatusCode estado, WebRequest solicitud) {
        ResponseEntity<Object> respuesta = super.handleExceptionInternal(excepcion, cuerpo, cabeceras, estado, solicitud);
        if (respuesta != null && respuesta.getBody() instanceof ProblemDetail problema) {
            problema.setProperty(PROPIEDAD_CODIGO, codigoParaEstado(estado).name());
            if (excepcion instanceof MethodArgumentNotValidException invalido && invalido.getFieldError() != null) {
                problema.setProperty(PROPIEDAD_CAMPO, invalido.getFieldError().getField());
            }
        }
        return respuesta;
    }

    static ErrorCode codigoParaEstado(HttpStatusCode estado) {
        return switch (estado.value()) {
            case 404 -> ComunErrorCode.RUTA_NO_ENCONTRADA;
            case 405 -> ComunErrorCode.METODO_NO_PERMITIDO;
            default -> estado.is5xxServerError() ? ComunErrorCode.ERROR_INTERNO : ComunErrorCode.SOLICITUD_INVALIDA;
        };
    }

    private static ProblemDetail problemaCon(ErrorCode codigo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(codigo.getEstadoHttp()), detalle);
        problema.setTitle(codigo.getDescripcion());
        problema.setProperty(PROPIEDAD_CODIGO, codigo.name());
        return problema;
    }
}
