package sporthub.users.services;

import java.time.OffsetDateTime;
import java.util.UUID;

public record User(
    UUID id,                                
    String email,    
    String firstName, 
    String lastName,
    Role role,
    boolean emailNotificationsEnabled,
    boolean inAppNotificationsEnabled,
    OffsetDateTime createdAt,
    long version) {

}