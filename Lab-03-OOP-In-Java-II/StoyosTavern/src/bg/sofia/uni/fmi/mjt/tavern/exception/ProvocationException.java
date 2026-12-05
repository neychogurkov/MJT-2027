package bg.sofia.uni.fmi.mjt.tavern.exception;

public abstract class ProvocationException extends RuntimeException {
    public ProvocationException(String message) {
        super(message);
    }
}