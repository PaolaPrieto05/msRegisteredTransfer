package co.com.bancolombia.usecase.consultartransferencias;

import co.com.bancolombia.model.cuenta.gateways.CuentaRepository;
import co.com.bancolombia.model.exception.AccesoDenegadoException;
import co.com.bancolombia.model.exception.RecursoNoEncontradoException;
import co.com.bancolombia.model.transferencia.Transferencia;
import co.com.bancolombia.model.transferencia.gateways.TransferenciaRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class ConsultarTransferenciasUseCase {

    static final int TAMANIO_MAXIMO = 100;

    private final CuentaRepository cuentas;
    private final TransferenciaRepository transferencias;

    public ConsultarTransferenciasUseCase(CuentaRepository cuentas, TransferenciaRepository transferencias) {
        this.cuentas = cuentas;
        this.transferencias = transferencias;
    }

    public Mono<Transferencia> consultar(String id, String documento) {
        return transferencias.buscarPorId(id)
                .switchIfEmpty(Mono.error(() -> new RecursoNoEncontradoException("Transferencia")))
                .flatMap(t -> validarTitular(t.getCuentaOrigen(), documento).thenReturn(t));
    }

    public Flux<Transferencia> listar(String numeroCuenta, String documento, int pagina, int tamanio) {
        int tamanioAcotado = Math.min(Math.max(tamanio, 1), TAMANIO_MAXIMO);
        return validarTitular(numeroCuenta, documento)
                .thenMany(transferencias.buscarPorCuenta(numeroCuenta, Math.max(pagina, 0), tamanioAcotado));
    }

    private Mono<Void> validarTitular(String numeroCuenta, String documento) {
        return cuentas.buscarPorNumero(numeroCuenta)
                .switchIfEmpty(Mono.error(() -> new RecursoNoEncontradoException("Cuenta")))
                .flatMap(c -> c.getTitularDocumento().equals(documento)
                        ? Mono.<Void>empty()
                        : Mono.error(new AccesoDenegadoException()))
                .then();
    }
}
