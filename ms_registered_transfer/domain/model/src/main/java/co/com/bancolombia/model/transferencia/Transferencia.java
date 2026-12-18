package co.com.bancolombia.model.transferencia;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Transferencia {
    private String id;
    private String cuentaOrigen;
    private String inscripcionId;
    private long valor;
    private long gmf;
    private EstadoTransferencia estado;
    private UUID referenciaRci;
    private Instant creadaUtc;
    private String descripcion;
    private UUID idempotencyKey;
}