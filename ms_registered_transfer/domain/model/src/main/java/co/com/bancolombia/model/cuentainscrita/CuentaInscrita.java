package co.com.bancolombia.model.cuentainscrita;
import co.com.bancolombia.model.cuenta.TipoCuenta;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CuentaInscrita {
    private String id;
    private String cuentaOrigen;
    private String bancoDestino;
    private String numeroDestino;
    private TipoCuenta tipoDestino;
    private String documentoBeneficiario;
    private EstadoInscripcion estado;
    private Instant inscritaUtc;
}