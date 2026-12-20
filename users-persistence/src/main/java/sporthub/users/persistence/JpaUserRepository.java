package sporthub.users.persistence;

import java.util.Optional;
import java.util.UUID;

import org.hibernate.exception.ConstraintViolationException;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import sporthub.users.services.User;
import sporthub.users.services.UserRepository;
import sporthub.users.services.exceptions.EmailTakenException;
import sporthub.users.services.exceptions.ProfileExistsException;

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
        try{
            repository.persistAndFlush(entity);
        }
        catch (ConstraintViolationException e){
            switch (e.getConstraintName()){
                case "app_user_email_uq": throw new EmailTakenException(user.email());
                case "app_user_pkey": throw new ProfileExistsException(user.id());
                case null, default: throw e;
            }
        }
        return UserEntityMapper.toDomain(repository.findById(user.id()));
    }

    @Override
    public User update(User changes) {
        UserEntity entity = repository.findById(changes.id());
        
        entity.setFirstName(changes.firstName()); 
        entity.setLastName(changes.lastName()); 
        entity.setEmailNotificationsEnabled(changes.emailNotificationsEnabled());
        entity.setInAppNotificationsEnabled(changes.inAppNotificationsEnabled());
        try{
            repository.flush();
        }
        catch (OptimisticLockException e){
            throw new sporthub.users.services.exceptions.ConcurrentUpdateException(changes.id());
        }

        return UserEntityMapper.toDomain(entity);
    }
    
}