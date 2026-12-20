package sporthub.users.api.errors;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import sporthub.users.api.errors.ValidationProblemBody.FieldError;


@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<FieldError> errors = new ArrayList<>();
        for (ConstraintViolation<?> v : exception.getConstraintViolations()) {
            String path = v.getPropertyPath().toString();               // "createUser.newUser.email"
            String field = path.substring(path.lastIndexOf('.') + 1);   // "email"
            errors.add(new FieldError("/" + field, v.getMessage()));
        }
        return Response.status(422)
            .type("application/problem+json")
            .entity(new ValidationProblemBody("about:blank", "Unprocessable Content", 422,
                "The request body is invalid", errors))
            .build();
    }
}
