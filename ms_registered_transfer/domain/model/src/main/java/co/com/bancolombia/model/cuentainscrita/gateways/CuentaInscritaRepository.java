package co.com.bancolombia.model.cuentainscrita.gateways;

import co.com.bancolombia.model.cuentainscrita.CuentaInscrita;
import reactor.core.publisher.Mono;

public interface CuentaInscritaRepository {
    Mono<CuentaInscrita> buscarPorId(String id);
}