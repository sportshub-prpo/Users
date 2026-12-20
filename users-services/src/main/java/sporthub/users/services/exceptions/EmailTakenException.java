package sporthub.users.services.exceptions;

public class EmailTakenException extends ConflictException{

    public EmailTakenException(String email){
        super("Email " + email + " is already in use");
    }
}