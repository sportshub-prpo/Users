package sporthub.users.api;

import java.util.UUID;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;


@ApplicationScoped
public class CurrentUser {

    private final UUID id;
    
    public CurrentUser(@ConfigProperty(name = "sporthub.dev-user-id") UUID id){
        this.id = id;
    }

    public UUID id(){
        return this.id;
    }

}