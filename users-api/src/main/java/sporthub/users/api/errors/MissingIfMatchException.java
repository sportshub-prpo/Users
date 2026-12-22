package sporthub.users.api.errors;

public class MissingIfMatchException extends RuntimeException {

    public MissingIfMatchException() {
        super("The If-Match header is required. Send the ETag from GET /users/me");
    }
}
