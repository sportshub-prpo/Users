package sporthub.users.services;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findById(UUID id);

    boolean emailExists(String email);

    User insert(User user);

    User update(User changes);
}