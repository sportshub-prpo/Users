package sporthub.users.api.errors;

public class EmptyUpdateException extends RuntimeException {

    public EmptyUpdateException() {
        super("must contain at least one field");
    }
}
