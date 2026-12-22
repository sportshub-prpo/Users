package sporthub.users.api;

import java.net.URI;
import java.util.UUID;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Response;
import sporthub.users.api.dto.NewUser;
import sporthub.users.api.dto.PublicUser;
import sporthub.users.api.dto.UserContact;
import sporthub.users.api.dto.UserUpdate;
import sporthub.users.api.errors.EmptyUpdateException;
import sporthub.users.api.errors.MissingIfMatchException;
import sporthub.users.api.generated.UsersApi;
import sporthub.users.services.Role;
import sporthub.users.services.User;
import sporthub.users.services.UserChanges;
import sporthub.users.services.UserService;
import sporthub.users.services.exceptions.VersionMismatchException;


public class UsersResource implements UsersApi {

    private final UserService userService;
    private final CurrentUser currentUser;

    @Inject
    public UsersResource(UserService userService, CurrentUser currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;
    }
    
    @Override
    public Response createUser(@Valid @NotNull NewUser newUser) {
        User user = userService.register(currentUser.id(), newUser.getEmail(), newUser.getFirstName(), newUser.getLastName(), Role.valueOf(newUser.getRole().name()));     
        return Response.created(URI.create("users/" + user.id()))
            .tag(String.valueOf(user.version()))
            .entity(UserDtoMapper.toUserDto(user))
            .build();
    }

    @Override
    public Response getMe() {
        User user = userService.get(currentUser.id());
        return Response.ok(UserDtoMapper.toUserDto(user))
            .tag(String.valueOf(user.version()))
            .build();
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
        if (userUpdate.getFirstName() == null 
            && userUpdate.getLastName() == null
            && userUpdate.getEmailNotificationsEnabled() == null 
            && userUpdate.getInAppNotificationsEnabled() == null) {
                throw new EmptyUpdateException();
            }
        if (ifMatch == null) {
            throw new MissingIfMatchException();
        }
        ifMatch = ifMatch.replace("\"", "");
        long longIfMatch;
        try{
            longIfMatch =  Long.valueOf(ifMatch);
        } catch(NumberFormatException e){
            throw new VersionMismatchException(currentUser.id());
        }
        User user = userService.update(
            currentUser.id(),
            longIfMatch, 
            new UserChanges(userUpdate.getFirstName(), userUpdate.getLastName(), userUpdate.getEmailNotificationsEnabled(), userUpdate.getInAppNotificationsEnabled())
        );
        return Response.ok(UserDtoMapper.toUserDto(user))
            .tag(String.valueOf(user.version()))
            .build();
    }
}