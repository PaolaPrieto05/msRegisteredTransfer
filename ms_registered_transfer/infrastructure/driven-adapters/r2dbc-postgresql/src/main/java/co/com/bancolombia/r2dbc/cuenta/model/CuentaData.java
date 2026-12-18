package co.com.bancolombia.r2dbc.cuenta.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("cuenta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaData {
    @Id
    private String numero;
    @Column("titular_documento")
    private String titularDocumento;
    private String tipo;
    private String estado;
    @Column("saldo_disponible")
    private long saldoDisponible;
    @Column("exenta_gmf")
    private boolean exentaGmf;
}