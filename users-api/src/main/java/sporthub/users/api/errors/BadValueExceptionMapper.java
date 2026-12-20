package sporthub.users.api.errors;

import com.fasterxml.jackson.databind.JsonMappingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import sporthub.users.api.errors.ValidationProblemBody.FieldError;

@Provider
public class BadValueExceptionMapper implements ExceptionMapper<WebApplicationException> {
    @Override
    public Response toResponse(WebApplicationException exception) {
        if (!(exception.getCause() instanceof JsonMappingException e)) {
            return exception.getResponse();
        }
        String field = e.getPath().isEmpty() ? "" : e.getPath().getLast().getFieldName();
        return Response.status(422).type("application/problem+json")
            .entity(new ValidationProblemBody("about:blank", "Unprocessable Content", 422,
                "The request body is invalid", List.of(new FieldError("/" + field, "has a value that is not allowed"))))
            .build();
    }
}
