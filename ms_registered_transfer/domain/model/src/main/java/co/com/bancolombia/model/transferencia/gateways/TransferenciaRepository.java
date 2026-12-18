package co.com.bancolombia.model.transferencia.gateways;

import co.com.bancolombia.model.transferencia.Transferencia;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface TransferenciaRepository {
    /**
     * Suma el valor de las transferencias de la cuenta en estado PENDIENTE,
     * EN_VERIFICACION o APROBADA, con creadaUtc en [desde, hasta). Devuelve 0 si no hay filas.
     */
    Mono<Long> sumarValorActivo(String cuentaOrigen, Instant desde, Instant hasta);
    Mono<Transferencia> guardar(Transferencia transferencia);
}