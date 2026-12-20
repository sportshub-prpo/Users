package sporthub.users.persistence;

import sporthub.users.services.User;

final class UserEntityMapper {

    static User toDomain(UserEntity entity){
        return new User(
            entity.getId(),
            entity.getEmail(),
            entity.getFirstName(),
            entity.getLastName(),
            entity.getRole(), 
            entity.isEmailNotificationsEnabled(),
            entity.isInAppNotificationsEnabled(), 
            entity.getCreatedAt(),
            entity.getVersion()
        );
    }

    static UserEntity toEntity(User user){
        UserEntity e =  new UserEntity();
        e.setId(user.id());
        e.setFirstName(user.firstName());
        e.setLastName(user.lastName());
        e.setEmail(user.email());
        e.setRole(user.role());
        e.setEmailNotificationsEnabled(user.emailNotificationsEnabled());
        e.setInAppNotificationsEnabled(user.inAppNotificationsEnabled());
        e.setCreatedAt(user.createdAt());

        return e;
    }
    
}