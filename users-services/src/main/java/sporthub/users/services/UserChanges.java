package sporthub.users.services;

public record UserChanges(
    String firstName,

    String lastName,

    Boolean emailNotificationsEnabled,

    Boolean inAppNotificationsEnabled
) {

}