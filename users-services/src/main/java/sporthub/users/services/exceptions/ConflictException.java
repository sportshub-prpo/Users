package sporthub.users.services.exceptions;

abstract public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
    
}