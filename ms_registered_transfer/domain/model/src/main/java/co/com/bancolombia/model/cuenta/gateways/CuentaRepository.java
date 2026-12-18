package co.com.bancolombia.model.cuenta.gateways;

import co.com.bancolombia.model.cuenta.Cuenta;
import reactor.core.publisher.Mono;

public interface CuentaRepository {
    Mono<Cuenta> buscarPorNumero(String numero);
    Mono<Cuenta> guardar(Cuenta cuenta);
}