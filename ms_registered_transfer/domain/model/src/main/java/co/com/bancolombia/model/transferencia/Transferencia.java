package co.com.bancolombia.model.transferencia;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Transferencia {
    private String id;
    private String cuentaOrigen;
    private String inscripcionId;
    private Long valor;
    private Long gmf;
    private EstadoTransferencia estado;
    private UUID referenciaRci;
    private Instant creadaUtc;
    private String descripcion;
    private UUID idempotencyKey;
}