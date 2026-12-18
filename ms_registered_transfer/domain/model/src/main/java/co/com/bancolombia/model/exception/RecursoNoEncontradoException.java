package co.com.bancolombia.model.exception;

public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String recurso) {
        super(recurso + " no encontrado");
    }
}