package sporthub.users.api.errors;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import sporthub.users.services.exceptions.VersionMismatchException;

// when a VersionMismatchException is thrown, answer with 412
@Provider
public class VersionMismatchExceptionMapper implements ExceptionMapper<VersionMismatchException> {

    @Override
    public Response toResponse(VersionMismatchException exception) {
        return Response.status(412)
            .type("application/problem+json")
            .entity(new ProblemBody("about:blank", "Precondition Failed", 412, exception.getMessage()))
            .build();
    }
}
