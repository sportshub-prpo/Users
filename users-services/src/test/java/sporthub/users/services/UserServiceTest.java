package sporthub.users.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import sporthub.users.services.exceptions.EmailTakenException;
import sporthub.users.services.exceptions.ProfileExistsException;
import sporthub.users.services.exceptions.UserNotFoundException;
import sporthub.users.services.exceptions.VersionMismatchException;

/** Tests the rules in UserService. The repository is a mock, so no database is needed. */
public class UserServiceTest {

    UserRepository users = mock();

    UserService service = new UserService(users, Clock.systemUTC());

    // An existing user that some tests start from
    UUID id = UUID.randomUUID();
    User ana = new User(id, "ana@sporthub.si", "Ana", "Novak", Role.STUDENT, true, true,
            OffsetDateTime.parse("2026-12-20T10:00:00Z"), 4);

    // --- register ---

    @Test
    void takenEmailIsRejected() {
        when(users.emailExists("ana@sporthub.si")).thenReturn(true);

        assertThrows(EmailTakenException.class,
                () -> service.register(UUID.randomUUID(), "ana@sporthub.si", "Ana", "Novak", Role.STUDENT));

        verify(users, never()).insert(any());
    }

    @Test
    void managerIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.register(id, "ana@sporthub.si", "Ana", "Novak", Role.MANAGER));

        verify(users, never()).insert(any());
    }

    @Test
    void secondProfileForTheSameLoginIsRejected() {
        when(users.findById(id)).thenReturn(Optional.of(ana));

        assertThrows(ProfileExistsException.class,
                () -> service.register(id, "other@sporthub.si", "Ana", "Novak", Role.STUDENT));

        verify(users, never()).insert(any());
    }

    @Test
    void newUserGetsDefaults() {
        when(users.insert(any())).thenAnswer(call -> call.getArgument(0)); // give back what was saved

        User saved = service.register(id, "ana@sporthub.si", "Ana", "Novak", Role.TRAINER);

        assertEquals(id, saved.id());
        assertEquals("ana@sporthub.si", saved.email());
        assertEquals("Ana", saved.firstName());
        assertEquals("Novak", saved.lastName());
        assertEquals(Role.TRAINER, saved.role());
        assertTrue(saved.emailNotificationsEnabled());
        assertTrue(saved.inAppNotificationsEnabled());
        assertNotNull(saved.createdAt());
    }

    // --- get ---

    @Test
    void unknownUserIsNotFound() {
        assertThrows(UserNotFoundException.class, () -> service.get(id));
    }

    // --- update ---

    @Test
    void updateChangesOnlyWhatWasSent() {
        when(users.findById(id)).thenReturn(Optional.of(ana));
        when(users.update(any())).thenAnswer(call -> call.getArgument(0));

        // new first name and email notifications off; the two nulls mean "not sent"
        User updated = service.update(id, 4, new UserChanges("Anja", null, false, null));

        // everything else must be the same as before
        User expected = new User(id, "ana@sporthub.si", "Anja", "Novak", Role.STUDENT, false, true,
                ana.createdAt(), 4);
        assertEquals(expected, updated);
    }

    @Test
    void updateWithAnOldVersionIsRejected() {
        when(users.findById(id)).thenReturn(Optional.of(ana)); // version 4

        assertThrows(VersionMismatchException.class,
                () -> service.update(id, 3, new UserChanges("Anja", null, null, null)));

        verify(users, never()).update(any());
    }
}
