package co.com.bancolombia.model.cuenta;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Cuenta {
    private String numero;
    private String titularDocumento;
    private TipoCuenta tipo;
    private EstadoCuenta estado;
    private BigDecimal saldoDisponible;
    private boolean exentaGmf;
}