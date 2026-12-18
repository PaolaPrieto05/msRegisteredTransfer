package co.com.bancolombia.model.exception;

public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException() {
        super("La cuenta no pertenece al cliente");
    }
}