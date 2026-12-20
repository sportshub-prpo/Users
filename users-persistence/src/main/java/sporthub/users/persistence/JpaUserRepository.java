package sporthub.users.persistence;

import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import sporthub.users.services.User;
import sporthub.users.services.UserRepository;

@ApplicationScoped
public class JpaUserRepository implements UserRepository{

    private final UserPanacheRepository repository;

    @Inject
    public JpaUserRepository(UserPanacheRepository repository) {   
        this.repository = repository;                              
    }

    @Override
    public Optional<User> findById(UUID id) {
        return repository.findByIdOptional(id).map(UserEntityMapper::toDomain);
    }

    @Override
    public boolean emailExists(String email) {
       return repository.count("lower(email) = lower(?1)", email) > 0;
    }

    @Override
    public User insert(User user) {
        UserEntity entity = UserEntityMapper.toEntity(user);
        repository.persistAndFlush(entity);
        return UserEntityMapper.toDomain(repository.findById(user.id()));
    }

    @Override
    public User update(User changes) {
        UserEntity entity = repository.findById(changes.id());
        
        entity.setFirstName(changes.firstName()); 
        entity.setLastName(changes.lastName()); 
        entity.setEmailNotificationsEnabled(changes.emailNotificationsEnabled());
        entity.setInAppNotificationsEnabled(changes.inAppNotificationsEnabled());

        repository.flush();
        return UserEntityMapper.toDomain(entity);
    }
    
}