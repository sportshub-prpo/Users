package sporthub.users.api;

import sporthub.users.api.dto.PublicUser;
import sporthub.users.services.User;
import sporthub.users.api.dto.UserContact;

final class UserDtoMapper{
    static PublicUser toPublicUser(User user){
        return new PublicUser(
            user.id(),
            user.firstName(),
            user.lastName(),
            sporthub.users.api.dto.Role.valueOf(user.role().name())
        );
    }

    static UserContact toContact(User user){
        return new UserContact(
            user.id(),
            user.email(),
            user.emailNotificationsEnabled(),
            user.inAppNotificationsEnabled()
        );
    }
}