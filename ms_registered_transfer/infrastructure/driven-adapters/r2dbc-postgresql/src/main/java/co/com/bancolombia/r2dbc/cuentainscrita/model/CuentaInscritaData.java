package co.com.bancolombia.r2dbc.cuentainscrita.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("cuenta_inscrita")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaInscritaData {
    @Id
    private String id;
    @Column("cuenta_origen")
    private String cuentaOrigen;
    @Column("banco_destino")
    private String bancoDestino;
    @Column("numero_destino")
    private String numeroDestino;
    @Column("tipo_destino")
    private String tipoDestino;
    @Column("documento_beneficiario")
    private String documentoBeneficiario;
    private String estado;
    @Column("inscrita_utc")
    private Instant inscritaUtc;
}