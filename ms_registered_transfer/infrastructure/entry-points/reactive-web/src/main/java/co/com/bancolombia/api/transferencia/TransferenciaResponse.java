package co.com.bancolombia.api.transferencia;

import co.com.bancolombia.model.transferencia.Transferencia;
import com.fasterxml.jackson.annotation.JsonProperty;

public record TransferenciaResponse(
        String id,
        String estado,
        long valor,
        long gmf,
        @JsonProperty("debito_total") long debitoTotal,
        @JsonProperty("cuenta_origen") String cuentaOrigen) {

    public static TransferenciaResponse desde(Transferencia t) {
        return new TransferenciaResponse(
                t.getId(),
                t.getEstado().name(),
                t.getValor(),
                t.getGmf(),
                t.getValor() + t.getGmf(),
                enmascarar(t.getCuentaOrigen()));
    }

    // Solo los últimos 4 dígitos (D-J).
    static String enmascarar(String numero) {
        String digitos = numero.replace("-", "");
        return "****" + digitos.substring(digitos.length() - 4);
    }
}