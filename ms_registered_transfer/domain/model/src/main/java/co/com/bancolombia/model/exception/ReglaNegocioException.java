package co.com.bancolombia.model.exception;

import lombok.Getter;

@Getter
public class ReglaNegocioException extends RuntimeException {

    public enum Codigo {
        SALDO_INSUFICIENTE, LIMITE_DIARIO, INSCRIPCION_NO_ACTIVA, CUENTA_NO_ACTIVA
    }

    private final Codigo codigo;

    public ReglaNegocioException(Codigo codigo) {
        super(codigo.name());
        this.codigo = codigo;
    }
}