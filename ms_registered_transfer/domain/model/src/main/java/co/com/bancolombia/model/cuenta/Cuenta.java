package co.com.bancolombia.model.cuenta;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Cuenta {
    private String numero;
    private String titularDocumento;
    private TipoCuenta tipo;
    private EstadoCuenta estado;
    private Long saldoDisponible;
    private boolean exentaGmf;
}