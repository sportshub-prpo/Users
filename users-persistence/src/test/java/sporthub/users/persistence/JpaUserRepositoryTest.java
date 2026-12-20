package sporthub.users.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import sporthub.users.services.Role;
import sporthub.users.services.User;
import sporthub.users.services.UserRepository;

/** Runs against a real PostgreSQL. @TestTransaction undoes the changes after each test. */
@QuarkusTest
class JpaUserRepositoryTest {

    @Inject
    UserRepository users;

    @Inject
    EntityManager em;

    private final User ana = new User(UUID.randomUUID(), "ana@sporthub.si", "Ana", "Novak", Role.TRAINER,
            true, false, OffsetDateTime.parse("2026-12-20T10:00:00Z"), 0);

    @Test
    @TestTransaction
    void insertedUserCanBeReadBack() {
        users.insert(ana);
        em.clear(); // forget the object in memory, so the next line really reads the table

        assertEquals(ana, users.findById(ana.id()).orElseThrow());
    }

    @Test
    @TestTransaction
    void unknownIdIsEmpty() {
        assertTrue(users.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    @TestTransaction
    void emailExistsIgnoresCapitals() {
        users.insert(ana);

        assertTrue(users.emailExists("ANA@SportHub.si"));
        assertFalse(users.emailExists("bor@sporthub.si"));
    }

    @Test
    @TestTransaction
    void updateSavesTheChangesAndRaisesTheVersion() {
        users.insert(ana);

        User updated = users.update(new User(ana.id(), ana.email(), "Anja", "Kos", ana.role(),
                false, true, ana.createdAt(), ana.version()));
        em.clear();

        User expected = new User(ana.id(), ana.email(), "Anja", "Kos", ana.role(),
                false, true, ana.createdAt(), 1);
        assertEquals(expected, updated);
        assertEquals(expected, users.findById(ana.id()).orElseThrow());
    }
}
