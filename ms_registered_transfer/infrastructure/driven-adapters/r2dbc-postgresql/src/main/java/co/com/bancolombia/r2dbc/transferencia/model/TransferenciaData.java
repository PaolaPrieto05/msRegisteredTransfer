package co.com.bancolombia.r2dbc.transferencia.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("transferencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferenciaData implements Persistable<String> {
    @Id
    private String id;
    @Column("cuenta_origen")
    private String cuentaOrigen;
    @Column("inscripcion_id")
    private String inscripcionId;
    private long valor;
    private long gmf;
    private String estado;
    @Column("referencia_rci")
    private UUID referenciaRci;
    @Column("creada_utc")
    private Instant creadaUtc;
    private String descripcion;
    @Column("idempotency_key")
    private UUID idempotencyKey;
    @Transient
    private boolean nueva;

    @Override
    public boolean isNew() {
        return nueva;
    }
}