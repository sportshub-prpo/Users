package sporthub.users.api.errors;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import sporthub.users.api.errors.ValidationProblemBody.FieldError;

@Provider
public class EmptyUpdateExceptionMapper implements ExceptionMapper<EmptyUpdateException> {
    @Override
    public Response toResponse(EmptyUpdateException exception) {
        // "" is a JSON Pointer to the whole body: no single field is wrong, the body is empty
        return Response.status(422).type("application/problem+json")
            .entity(new ValidationProblemBody("about:blank", "Unprocessable Content", 422,
                "The request body is invalid", List.of(new FieldError("", exception.getMessage()))))
            .build();
    }
}
