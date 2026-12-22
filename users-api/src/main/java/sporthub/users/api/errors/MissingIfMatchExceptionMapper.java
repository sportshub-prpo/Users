package sporthub.users.api.errors;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class MissingIfMatchExceptionMapper implements ExceptionMapper<MissingIfMatchException> {

    @Override
    public Response toResponse(MissingIfMatchException exception) {
        return Response.status(428)
            .type("application/problem+json")
            .entity(new ProblemBody("about:blank", "Precondition Required", 428, exception.getMessage()))
            .build();
    }

}
