package sporthub.users.api.errors;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import sporthub.users.services.exceptions.UserNotFoundException;

@Provider
public class UserNotFoundExceptionMapper implements ExceptionMapper<UserNotFoundException>{

    @Override
    public Response toResponse(UserNotFoundException exception) {
        return Response.status(404)
            .type("application/problem+json")
            .entity(new ProblemBody("about:blank", "Not Found", 404, exception.getMessage()))
            .build(); 
    }
    
    
}