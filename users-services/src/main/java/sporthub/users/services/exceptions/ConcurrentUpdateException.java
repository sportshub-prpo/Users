package sporthub.users.services.exceptions;
import java.util.UUID;

public class ConcurrentUpdateException extends ConflictException {

    public ConcurrentUpdateException(UUID userId) {
        super("this user has been updated by another process in the same moment");
    }
    
}