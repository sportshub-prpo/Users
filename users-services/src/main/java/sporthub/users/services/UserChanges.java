package sporthub.users.services;

// STEP 2: the fields a user may change in their profile
public record UserChanges(
    String firstName,

    String lastName,

    Boolean emailNotificationsEnabled,

    Boolean inAppNotificationsEnabled
) {

}