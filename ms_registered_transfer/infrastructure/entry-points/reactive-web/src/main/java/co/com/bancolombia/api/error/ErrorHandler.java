package co.com.bancolombia.api.error;

import co.com.bancolombia.model.exception.AccesoDenegadoException;
import co.com.bancolombia.model.exception.RecursoNoEncontradoException;
import co.com.bancolombia.model.exception.ReglaNegocioException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

@Slf4j
@Component
@Order(-2)
@RequiredArgsConstructor
public class ErrorHandler implements WebExceptionHandler {

    private final ServerCodecConfigurer codecs;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }
        Respuesta respuesta = mapear(ex);
        return ServerResponse.status(respuesta.estado())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(respuesta.cuerpo())
                .flatMap(response -> response.writeTo(exchange, new ServerResponse.Context() {
                    @Override
                    public java.util.List<org.springframework.http.codec.HttpMessageWriter<?>> messageWriters() {
                        return codecs.getWriters();
                    }

                    @Override
                    public java.util.List<org.springframework.web.reactive.result.view.ViewResolver> viewResolvers() {
                        return java.util.List.of();
                    }
                }));
    }

    private static Respuesta mapear(Throwable ex) {
        return switch (ex) {
            case ServerWebInputException e -> new Respuesta(HttpStatus.BAD_REQUEST,
                    new ApiError("PETICION_INVALIDA", e.getReason()));
            case ConstraintViolationException e -> new Respuesta(HttpStatus.BAD_REQUEST,
                    new ApiError("PETICION_INVALIDA", mensajes(e)));
            case AccesoDenegadoException e -> new Respuesta(HttpStatus.FORBIDDEN,
                    new ApiError("ACCESO_DENEGADO", e.getMessage()));
            case RecursoNoEncontradoException e -> new Respuesta(HttpStatus.NOT_FOUND,
                    new ApiError("NO_ENCONTRADO", e.getMessage()));
            case ReglaNegocioException e -> new Respuesta(HttpStatus.UNPROCESSABLE_ENTITY,
                    new ApiError(e.getCodigo().name(), e.getMessage()));
            // Idempotency-Key repetida (índice UNIQUE). El hash del cuerpo llega en Parte 2.
            case DataIntegrityViolationException e -> new Respuesta(HttpStatus.CONFLICT,
                    new ApiError("CONFLICTO", "Solicitud duplicada"));
            default -> {
                log.error("Error no controlado", ex);
                yield new Respuesta(HttpStatus.INTERNAL_SERVER_ERROR, new ApiError("ERROR_INTERNO", "Error interno"));
            }
        };
    }

    private static String mensajes(ConstraintViolationException e) {
        return e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
    }

    private record Respuesta(HttpStatus estado, ApiError cuerpo) {
    }
}