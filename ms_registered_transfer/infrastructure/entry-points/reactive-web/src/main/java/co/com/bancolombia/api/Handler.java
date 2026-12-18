package co.com.bancolombia.api;

import co.com.bancolombia.api.transferencia.RegistrarTransferenciaRequest;
import co.com.bancolombia.api.transferencia.TransferenciaResponse;
import co.com.bancolombia.usecase.consultartransferencias.ConsultarTransferenciasUseCase;
import co.com.bancolombia.usecase.registroTransferencia.RegistrarTransferenciaUseCase;
import co.com.bancolombia.usecase.registroTransferencia.utils.RegistrarTransferenciaCommand;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class Handler {

    private static final String CLAIM_DOCUMENTO = "documento";
    private static final int TAMANIO_POR_DEFECTO = 20;

    private final RegistrarTransferenciaUseCase registrarTransferencia;
    private final ConsultarTransferenciasUseCase consultarTransferencias;
    private final Validator validator;

    public Mono<ServerResponse> registrar(ServerRequest request) {
        return Mono.zip(idempotencyKey(request), documento(request), cuerpoValido(request))
                .flatMap(t -> registrarTransferencia.ejecutar(new RegistrarTransferenciaCommand(
                        t.getT1(), t.getT2(), t.getT3().cuentaOrigen(), t.getT3().inscripcionId(),
                        t.getT3().valor(), t.getT3().descripcion())))
                .map(TransferenciaResponse::desde)
                .flatMap(r -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(r));
    }

    public Mono<ServerResponse> consultar(ServerRequest request) {
        String id = request.pathVariable("id");
        return documento(request)
                .flatMap(doc -> consultarTransferencias.consultar(id, doc))
                .map(TransferenciaResponse::desde)
                .flatMap(this::respuestaOk);
    }

    public Mono<ServerResponse> listar(ServerRequest request) {
        String numero = request.pathVariable("numero");
        return documento(request)
                .flatMap(doc -> consultarTransferencias.listar(numero, doc, pagina(request), tamanio(request))
                        .map(TransferenciaResponse::desde)
                        .collectList())
                .flatMap(this::respuestaOk);
    }

    private Mono<ServerResponse> respuestaOk(Object cuerpo) {
        return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(cuerpo);
    }

    private static Mono<UUID> idempotencyKey(ServerRequest request) {
        return Mono.justOrEmpty(request.headers().firstHeader("Idempotency-Key"))
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException("Header Idempotency-Key obligatorio")))
                .flatMap(valor -> Mono.fromCallable(() -> UUID.fromString(valor))
                        .onErrorMap(IllegalArgumentException.class,
                                e -> new ServerWebInputException("Idempotency-Key debe ser un UUID")));
    }

    private static Mono<String> documento(ServerRequest request) {
        return request.principal()
                .cast(JwtAuthenticationToken.class)
                .map(auth -> auth.getToken().getClaimAsString(CLAIM_DOCUMENTO));
    }

    private Mono<RegistrarTransferenciaRequest> cuerpoValido(ServerRequest request) {
        return request.bodyToMono(RegistrarTransferenciaRequest.class)
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException("Cuerpo de la petición obligatorio")))
                .flatMap(this::validar);
    }

    private Mono<RegistrarTransferenciaRequest> validar(RegistrarTransferenciaRequest body) {
        var violaciones = validator.validate(body);
        return violaciones.isEmpty()
                ? Mono.just(body)
                : Mono.error(new ConstraintViolationException(violaciones));
    }

    // Se leen dentro de flatMap para que los errores se propaguen como señal reactiva.
    private static int pagina(ServerRequest request) {
        return entero(request, "pagina", 0);
    }

    private static int tamanio(ServerRequest request) {
        return entero(request, "tamanio", TAMANIO_POR_DEFECTO);
    }

    private static int entero(ServerRequest request, String nombre, int porDefecto) {
        return request.queryParam(nombre)
                .map(valor -> {
                    try {
                        return Integer.parseInt(valor);
                    } catch (NumberFormatException e) {
                        throw new ServerWebInputException("Parámetro '" + nombre + "' debe ser entero");
                    }
                })
                .orElse(porDefecto);
    }
}