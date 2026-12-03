package co.com.crediya.autenticacion.infrastructure.adapter.in.web;

import co.com.crediya.autenticacion.domain.exception.AccesoDenegadoException;
import co.com.crediya.autenticacion.domain.exception.CredencialesInvalidasException;
import co.com.crediya.autenticacion.domain.exception.RecursoDuplicadoException;
import co.com.crediya.autenticacion.domain.exception.ValidacionException;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;

import java.util.List;

/**
 * Traduce toda excepcion a un JSON claro con su codigo HTTP correcto.
 */
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalExcepciones.class);

    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<ErrorResponse> validacion(ValidacionException e, ServerHttpRequest request) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage(), e.getErrores(), request);
    }

    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorResponse> entradaInvalida(ServerWebInputException e, ServerHttpRequest request) {
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo o los parametros de la peticion no son validos",
                List.of("Revise el formato JSON, las fechas (yyyy-MM-dd) y los valores numericos"), request);
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorResponse> credenciales(CredencialesInvalidasException e, ServerHttpRequest request) {
        return responder(HttpStatus.UNAUTHORIZED, e.getMessage(), List.of(), request);
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<ErrorResponse> accesoDenegado(AccesoDenegadoException e, ServerHttpRequest request) {
        return responder(HttpStatus.FORBIDDEN, e.getMessage(), List.of(), request);
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> duplicado(RecursoDuplicadoException e, ServerHttpRequest request) {
        return responder(HttpStatus.CONFLICT, e.getMessage(), List.of(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> integridad(DataIntegrityViolationException e, ServerHttpRequest request) {
        log.warn("Violacion de integridad en BD: {}", e.getMessage());
        return responder(HttpStatus.CONFLICT, "El registro entra en conflicto con datos existentes",
                List.of(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> inesperado(Exception e, ServerHttpRequest request) {
        log.error("Error inesperado en {}", request.getPath(), e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrio un error interno. Intente de nuevo mas tarde", List.of(), request);
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus estado, String mensaje, List<String> detalles,
                                                    ServerHttpRequest request) {
        if (estado.is4xxClientError()) {
            log.warn("{} {} -> {} {}", request.getMethod(), request.getPath(), estado.value(), mensaje);
        }
        return ResponseEntity.status(estado)
                .body(ErrorResponse.de(estado, mensaje, detalles, request.getPath().value()));
    }
}
