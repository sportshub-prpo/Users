package sporthub.users.services.exceptions;

import java.util.UUID;

public class ProfileExistsException extends ConflictException {
    public ProfileExistsException(UUID id){
        super("User " + id + " already exists");
    }
    
}