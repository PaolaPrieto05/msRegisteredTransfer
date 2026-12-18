package co.com.bancolombia.r2dbc.transferencia;

import co.com.bancolombia.model.transferencia.EstadoTransferencia;
import co.com.bancolombia.model.transferencia.Transferencia;
import co.com.bancolombia.model.transferencia.gateways.TransferenciaRepository;
import co.com.bancolombia.r2dbc.transferencia.model.TransferenciaData;
import co.com.bancolombia.r2dbc.transferencia.repository.TransferenciaDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class TransferenciaRepositoryAdapter implements TransferenciaRepository {

    private final TransferenciaDataRepository repository;

    @Override
    public Mono<Long> sumarValorActivo(String cuentaOrigen, Instant desde, Instant hasta) {
        return repository.sumarValorActivo(cuentaOrigen, desde, hasta);
    }

    @Override
    public Mono<Transferencia> guardar(Transferencia transferencia) {
        return repository.existsById(transferencia.getId())
                .flatMap(existe -> repository.save(aData(transferencia, !existe)))
                .map(TransferenciaRepositoryAdapter::aDominio);
    }

    @Override
    public Mono<Transferencia> buscarPorId(String id) {
        return repository.findById(id).map(TransferenciaRepositoryAdapter::aDominio);
    }

    @Override
    public Flux<Transferencia> buscarPorCuenta(String cuentaOrigen, int pagina, int tamanio) {
        return repository.buscarPorCuenta(cuentaOrigen, tamanio, (long) pagina * tamanio)
                .map(TransferenciaRepositoryAdapter::aDominio);
    }

    private static Transferencia aDominio(TransferenciaData d) {
        return Transferencia.builder()
                .id(d.getId())
                .cuentaOrigen(d.getCuentaOrigen())
                .inscripcionId(d.getInscripcionId())
                .valor(d.getValor())
                .gmf(d.getGmf())
                .estado(EstadoTransferencia.valueOf(d.getEstado()))
                .referenciaRci(d.getReferenciaRci())
                .creadaUtc(d.getCreadaUtc())
                .descripcion(d.getDescripcion())
                .idempotencyKey(d.getIdempotencyKey())
                .build();
    }

    private static TransferenciaData aData(Transferencia t, boolean nueva) {
        return TransferenciaData.builder()
                .id(t.getId())
                .cuentaOrigen(t.getCuentaOrigen())
                .inscripcionId(t.getInscripcionId())
                .valor(t.getValor())
                .gmf(t.getGmf())
                .estado(t.getEstado().name())
                .referenciaRci(t.getReferenciaRci())
                .creadaUtc(t.getCreadaUtc())
                .descripcion(t.getDescripcion())
                .idempotencyKey(t.getIdempotencyKey())
                .nueva(nueva)
                .build();
    }
}