package sporthub.users.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.narayana.jta.QuarkusTransaction;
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
import sporthub.users.services.exceptions.ConcurrentUpdateException;
import sporthub.users.services.exceptions.EmailTakenException;
import sporthub.users.services.exceptions.ProfileExistsException;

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

    @Test
    @TestTransaction
    void databaseRejectsTheSameEmail() {
        users.insert(ana);

        assertThrows(EmailTakenException.class, () -> users.insert(user(UUID.randomUUID(), "ANA@sporthub.si")));
    }

    @Test
    @TestTransaction
    void databaseRejectsTheSameId() {
        users.insert(ana);
        em.clear();

        assertThrows(ProfileExistsException.class, () -> users.insert(user(ana.id(), "bor@sporthub.si")));
    }

    /** Two real transactions: the first one has loaded the row when the second one changes it. */
    @Test
    void slowerOfTwoUpdatesIsRejected() {
        User first = user(ana.id(), "first@sporthub.si");
        User second = user(ana.id(), "second@sporthub.si");
        QuarkusTransaction.requiringNew().run(() -> users.insert(ana));
        try {
            assertThrows(ConcurrentUpdateException.class, () -> QuarkusTransaction.requiringNew().run(() -> {
                users.findById(ana.id());
                QuarkusTransaction.requiringNew().run(() -> users.update(first));
                users.update(second);
            }));
        } finally {
            // no @TestTransaction here, so the row has to be removed by hand
            QuarkusTransaction.requiringNew().run(() -> em.createQuery("delete from UserEntity").executeUpdate());
        }
    }

    private static User user(UUID id, String email) {
        return new User(id, email, "Bor", email, Role.STUDENT, true, true,
                OffsetDateTime.parse("2026-12-20T11:00:00Z"), 0);
    }
}
