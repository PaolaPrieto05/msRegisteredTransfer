package co.com.bancolombia.r2dbc.cuenta;

import co.com.bancolombia.model.cuenta.Cuenta;
import co.com.bancolombia.model.cuenta.EstadoCuenta;
import co.com.bancolombia.model.cuenta.TipoCuenta;
import co.com.bancolombia.model.cuenta.gateways.CuentaRepository;
import co.com.bancolombia.r2dbc.cuenta.model.CuentaData;
import co.com.bancolombia.r2dbc.cuenta.repository.CuentaDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CuentaRepositoryAdapter implements CuentaRepository {

    private final CuentaDataRepository repository;

    @Override
    public Mono<Cuenta> buscarPorNumero(String numero) {
        return repository.findById(numero).map(CuentaRepositoryAdapter::aDominio);
    }

    @Override
    public Mono<Cuenta> guardar(Cuenta cuenta) {
        return repository.save(aData(cuenta)).map(CuentaRepositoryAdapter::aDominio);
    }

    private static Cuenta aDominio(CuentaData d) {
        return Cuenta.builder()
                .numero(d.getNumero())
                .titularDocumento(d.getTitularDocumento())
                .tipo(TipoCuenta.valueOf(d.getTipo()))
                .estado(EstadoCuenta.valueOf(d.getEstado()))
                .saldoDisponible(d.getSaldoDisponible())
                .exentaGmf(d.isExentaGmf())
                .build();
    }

    private static CuentaData aData(Cuenta c) {
        return CuentaData.builder()
                .numero(c.getNumero())
                .titularDocumento(c.getTitularDocumento())
                .tipo(c.getTipo().name())
                .estado(c.getEstado().name())
                .saldoDisponible(c.getSaldoDisponible())
                .exentaGmf(c.isExentaGmf())
                .build();
    }
}