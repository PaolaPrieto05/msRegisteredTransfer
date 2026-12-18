package co.com.bancolombia.r2dbc.cuentainscrita.repository;

import co.com.bancolombia.r2dbc.cuentainscrita.model.CuentaInscritaData;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CuentaInscritaDataRepository extends ReactiveCrudRepository<CuentaInscritaData, String> {
}