package sporthub.users.api.errors;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import sporthub.users.api.errors.ValidationProblemBody.FieldError;

@Provider
public class UnknownFieldExceptionMapper implements ExceptionMapper<MismatchedInputException> {
    @Override
    public Response toResponse(MismatchedInputException exception) {
        String field = exception.getPath().isEmpty() ? "" : exception.getPath().getLast().getFieldName();
        return Response.status(422).type("application/problem+json")
            .entity(new ValidationProblemBody("about:blank", "Unprocessable Content", 422,
                "The request body is invalid", List.of(new FieldError("/" + field, exception.getOriginalMessage()))))
            .build();
    }
}
