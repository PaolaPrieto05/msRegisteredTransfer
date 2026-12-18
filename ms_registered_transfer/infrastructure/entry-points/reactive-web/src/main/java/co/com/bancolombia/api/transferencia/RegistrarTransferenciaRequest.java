package co.com.bancolombia.api.transferencia;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RegistrarTransferenciaRequest(
        @JsonProperty("cuenta_origen") @NotBlank String cuentaOrigen,
        @JsonProperty("inscripcion_id") @NotBlank String inscripcionId,
        @Positive long valor,
        @Size(max = 40) String descripcion) {
}