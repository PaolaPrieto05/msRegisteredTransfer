package co.com.bancolombia.r2dbc.cuenta.repository;

import co.com.bancolombia.r2dbc.cuenta.model.CuentaData;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CuentaDataRepository extends ReactiveCrudRepository<CuentaData, String> {
}