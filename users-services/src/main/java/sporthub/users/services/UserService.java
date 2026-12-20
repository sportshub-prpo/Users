package sporthub.users.services;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import sporthub.users.services.exceptions.EmailTakenException;
import sporthub.users.services.exceptions.ProfileExistsException;
import sporthub.users.services.exceptions.UserNotFoundException;
import sporthub.users.services.exceptions.VersionMismatchException;

@ApplicationScoped
public class UserService {
    private final UserRepository userRepository;
    private final Clock clock; 
    @Inject
    public UserService(UserRepository userRepository, Clock clock) {
        this.userRepository = userRepository;
        this.clock = clock;
    }
    
    public User get(UUID id){
        return userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional
    public User register(UUID id, String email, String firstName, String lastName, Role role){
        if (role == Role.MANAGER){
            throw new IllegalArgumentException("cannot use role Manager");
        }
        if (userRepository.findById(id).isPresent()){
            throw new ProfileExistsException(id);
        }
        if (userRepository.emailExists(email)){
            throw new EmailTakenException(email);
        }
        
        return userRepository.insert(new User(id, email, firstName, lastName, role, true, true, OffsetDateTime.now(clock).truncatedTo(ChronoUnit.MICROS), 0));
    }

    @Transactional
    public User update(UUID id, long expectedVersion, UserChanges changes){
        User user = get(id);
        if(expectedVersion != user.version()) throw new VersionMismatchException(id);
        User newUser = new User(
            user.id(),
            user.email(),
            changes.firstName() != null ? changes.firstName() : user.firstName(),
            changes.lastName() != null ? changes.lastName() : user.lastName(),
            user.role(),
            changes.emailNotificationsEnabled() != null ? changes.emailNotificationsEnabled() : user.emailNotificationsEnabled(),
            changes.inAppNotificationsEnabled() != null ? changes.inAppNotificationsEnabled() : user.inAppNotificationsEnabled(),
            user.createdAt(),
            user.version()
        );
        return userRepository.update(newUser);
    }
}