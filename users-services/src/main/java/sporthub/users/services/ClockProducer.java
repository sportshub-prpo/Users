package sporthub.users.services;

import java.time.Clock;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;

@ApplicationScoped
public class ClockProducer {
    @Produces
    @Singleton
    Clock clock(){
        return Clock.systemUTC();
    }
}