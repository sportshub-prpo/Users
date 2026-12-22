package sporthub.users.api.errors;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import sporthub.users.services.exceptions.ConflictException;

// when a ConflictException is thrown, answer with 409
@Provider
public class ConflictExceptionMapper implements ExceptionMapper<ConflictException> {

    @Override
    public Response toResponse(ConflictException exception) {
        return Response.status(409)
            .type("application/problem+json")
            .entity(new ProblemBody("about:blank", "Conflict", 409, exception.getMessage()))
            .build(); 
    }
}
