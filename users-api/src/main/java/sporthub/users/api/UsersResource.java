package sporthub.users.api;

import java.util.UUID;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Response;
import sporthub.users.api.dto.NewUser;
import sporthub.users.api.dto.PublicUser;
import sporthub.users.api.dto.UserContact;
import sporthub.users.api.dto.UserUpdate;
import sporthub.users.api.generated.UsersApi;
import sporthub.users.services.UserService;


public class UsersResource implements UsersApi {

    private final UserService userService;

    @Inject
    public UsersResource(UserService userService) {
        this.userService = userService;
    }
    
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
        PublicUser publicUser = UserDtoMapper.toPublicUser(userService.get(userId));
        return Response.ok(publicUser).build();
    }

    @Override
    public Response getUserContact(UUID userId) {
        UserContact userContact = UserDtoMapper.toContact(userService.get(userId));
        return Response.ok(userContact).build();
    }

    @Override
    public Response updateMe(@Valid @NotNull UserUpdate userUpdate, String ifMatch) {
        return Response.status(501).build();
    }
}