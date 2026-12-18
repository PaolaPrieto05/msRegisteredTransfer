package co.com.bancolombia.r2dbc.transferencia.repository;

import co.com.bancolombia.r2dbc.transferencia.model.TransferenciaData;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface TransferenciaDataRepository extends ReactiveCrudRepository<TransferenciaData, String> {

    // Usa el índice (cuenta_origen, creada_utc). Nunca suma el histórico completo sin rango.
    @Query("""
            SELECT CAST(COALESCE(SUM(valor), 0) AS BIGINT) FROM transferencia
            WHERE cuenta_origen = :cuenta
              AND creada_utc >= :desde AND creada_utc < :hasta
              AND estado IN ('PENDIENTE', 'EN_VERIFICACION', 'APROBADA')
            """)
    Mono<Long> sumarValorActivo(@Param("cuenta") String cuenta,
                                @Param("desde") Instant desde,
                                @Param("hasta") Instant hasta);

    @Query("""
            SELECT * FROM transferencia
            WHERE cuenta_origen = :cuenta
            ORDER BY creada_utc DESC
            LIMIT :limite OFFSET :offset
            """)
    Flux<TransferenciaData> buscarPorCuenta(@Param("cuenta") String cuenta,
                                            @Param("limite") int limite,
                                            @Param("offset") long offset);
}