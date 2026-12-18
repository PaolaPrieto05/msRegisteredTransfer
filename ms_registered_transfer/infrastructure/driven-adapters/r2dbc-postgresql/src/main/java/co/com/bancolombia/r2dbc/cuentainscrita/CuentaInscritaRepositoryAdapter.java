package co.com.bancolombia.r2dbc.cuentainscrita;

import co.com.bancolombia.model.cuenta.TipoCuenta;
import co.com.bancolombia.model.cuentainscrita.CuentaInscrita;
import co.com.bancolombia.model.cuentainscrita.EstadoInscripcion;
import co.com.bancolombia.model.cuentainscrita.gateways.CuentaInscritaRepository;
import co.com.bancolombia.r2dbc.cuentainscrita.model.CuentaInscritaData;
import co.com.bancolombia.r2dbc.cuentainscrita.repository.CuentaInscritaDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CuentaInscritaRepositoryAdapter implements CuentaInscritaRepository {

    private final CuentaInscritaDataRepository repository;

    @Override
    public Mono<CuentaInscrita> buscarPorId(String id) {
        return repository.findById(id).map(CuentaInscritaRepositoryAdapter::aDominio);
    }

    private static CuentaInscrita aDominio(CuentaInscritaData d) {
        return CuentaInscrita.builder()
                .id(d.getId())
                .cuentaOrigen(d.getCuentaOrigen())
                .bancoDestino(d.getBancoDestino())
                .numeroDestino(d.getNumeroDestino())
                .tipoDestino(TipoCuenta.valueOf(d.getTipoDestino()))
                .documentoBeneficiario(d.getDocumentoBeneficiario())
                .estado(EstadoInscripcion.valueOf(d.getEstado()))
                .inscritaUtc(d.getInscritaUtc())
                .build();
    }
}