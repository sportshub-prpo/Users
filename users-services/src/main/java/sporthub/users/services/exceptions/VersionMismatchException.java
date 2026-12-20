package sporthub.users.services.exceptions;

import java.util.UUID;

public class VersionMismatchException extends RuntimeException {
    public VersionMismatchException(UUID id){
        super("Profile has changed since last update");
    }
}