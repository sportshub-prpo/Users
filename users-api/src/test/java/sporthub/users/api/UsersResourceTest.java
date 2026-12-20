package sporthub.users.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import sporthub.users.services.Role;
import sporthub.users.services.User;
import sporthub.users.services.UserService;

/** Calls the real HTTP endpoints; the data is in a real PostgreSQL. */
@QuarkusTest
class UsersResourceTest {

    @Inject
    UserService userService;

    @Test
    void publicProfileHasNoEmail() {
        User ana = registerAna();

        given().when().get("/v1/users/{id}", ana.id())
                .then().statusCode(200)
                .body("id", equalTo(ana.id().toString()))
                .body("firstName", equalTo("Ana"))
                .body("lastName", equalTo("Novak"))
                .body("role", equalTo("TRAINER"))
                .body("$", not(hasKey("email")));
    }

    @Test
    void contactHasEmailAndSettings() {
        User ana = registerAna();

        given().when().get("/v1/users/{id}/contact", ana.id())
                .then().statusCode(200)
                .body("id", equalTo(ana.id().toString()))
                .body("email", equalTo(ana.email()))
                .body("emailNotificationsEnabled", equalTo(true))
                .body("inAppNotificationsEnabled", equalTo(true));
    }

    @Test
    void unknownUserGives404() {
        UUID id = UUID.randomUUID();

        given().when().get("/v1/users/{id}", id)
                .then().statusCode(404)
                .contentType("application/problem+json")
                .body("title", equalTo("Not Found"))
                .body("status", equalTo(404))
                .body("detail", containsString(id.toString()));
    }

    @Test
    void invalidFieldsGive422WithEveryError() {
        given().contentType("application/json")
                .body("""
                        {"email": "not-an-email", "firstName": "", "lastName": "Novak", "role": "STUDENT"}
                        """)
                .when().post("/v1/users")
                .then().statusCode(422)
                .contentType("application/problem+json")
                .body("status", equalTo(422))
                .body("errors.pointer", containsInAnyOrder("/email", "/firstName"));
    }

    /** These rows stay in the test database, so every test uses a new id and email. */
    private User registerAna() {
        UUID id = UUID.randomUUID();
        return userService.register(id, id + "@sporthub.si", "Ana", "Novak", Role.TRAINER);
    }
}
