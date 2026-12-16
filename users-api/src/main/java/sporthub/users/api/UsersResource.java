package sporthub.users.api;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Response;
import sporthub.users.api.dto.NewUser;
import sporthub.users.api.dto.UserUpdate;
import sporthub.users.api.generated.UsersApi;

public class UsersResource implements UsersApi {

    @Override
    public Response createUser(@Valid @NotNull NewUser newUser) {
        return Response.status(501).build();        
    }

    @Override
    public Response getMe() {
        return Response.status(501).build();        
    }

    @Override
    public Response getUser(UUID userId) {
        return Response.status(501).build();
    }

    @Override
    public Response getUserContact(UUID userId) {
        return Response.status(501).build();
    }

    @Override
    public Response updateMe(@Valid @NotNull UserUpdate userUpdate, String ifMatch) {
        return Response.status(501).build();
    }
}