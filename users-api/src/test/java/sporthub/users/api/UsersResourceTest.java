package sporthub.users.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sporthub.users.services.Role;
import sporthub.users.services.User;
import sporthub.users.services.UserService;

/** Calls the real HTTP endpoints; the data is in a real PostgreSQL. */
@QuarkusTest
class UsersResourceTest {

    @Inject
    UserService userService;

    /** Replaces the logged-in user: every test is a new person. */
    @InjectMock
    CurrentUser currentUser;

    private final UUID me = UUID.randomUUID();

    @BeforeEach
    void logIn() {
        when(currentUser.id()).thenReturn(me);
    }

    // ---- GET /users/{id} and /users/{id}/contact ----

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

    // ---- POST /users and GET /users/me ----

    @Test
    void registerThenGetMe() {
        given().contentType("application/json")
                .body(newUser(me + "@sporthub.si", "STUDENT"))
                .when().post("/v1/users")
                .then().statusCode(201)
                .header("Location", endsWith("/v1/users/" + me))
                .header("ETag", "\"0\"")
                .body("id", equalTo(me.toString()))
                .body("role", equalTo("STUDENT"))
                .body("emailNotificationsEnabled", equalTo(true));

        given().when().get("/v1/users/me")
                .then().statusCode(200)
                .header("ETag", "\"0\"")
                .body("firstName", equalTo("Bor"))
                .body("email", equalTo(me + "@sporthub.si"));
    }

    @Test
    void getMeBeforeRegisteringGives404() {
        given().when().get("/v1/users/me").then().statusCode(404);
    }

    @Test
    void sameEmailGives409() {
        User ana = registerAna();

        given().contentType("application/json")
                .body(newUser(ana.email().toUpperCase(), "STUDENT"))
                .when().post("/v1/users")
                .then().statusCode(409)
                .contentType("application/problem+json")
                .body("status", equalTo(409));
    }

    // ---- PATCH /users/me ----

    @Test
    void updateChangesOnlyWhatWasSent() {
        registerMe();

        given().contentType("application/json").header("If-Match", "\"0\"")
                .body("""
                        {"firstName": "Anja", "emailNotificationsEnabled": false}
                        """)
                .when().patch("/v1/users/me")
                .then().statusCode(200)
                .header("ETag", "\"1\"")
                .body("firstName", equalTo("Anja"))
                .body("lastName", equalTo("Novak"))
                .body("emailNotificationsEnabled", equalTo(false))
                .body("inAppNotificationsEnabled", equalTo(true));
    }

    @Test
    void oldETagGives412() {
        registerMe();
        rename("\"0\"").then().statusCode(200);

        rename("\"0\"").then().statusCode(412)
                .contentType("application/problem+json")
                .body("status", equalTo(412));
    }

    @Test
    void missingIfMatchGives428() {
        registerMe();

        given().contentType("application/json")
                .body("""
                        {"firstName": "Anja"}
                        """)
                .when().patch("/v1/users/me")
                .then().statusCode(428)
                .contentType("application/problem+json")
                .body("status", equalTo(428));
    }

    @Test
    void ifMatchThatIsNotANumberGives412() {
        registerMe();

        rename("\"abc\"").then().statusCode(412);
    }

    @Test
    void emailCannotBeChanged() {
        registerMe();

        given().contentType("application/json").header("If-Match", "\"0\"")
                .body("""
                        {"email": "new@sporthub.si"}
                        """)
                .when().patch("/v1/users/me")
                .then().statusCode(422)
                .body("errors.pointer", hasItem("/email"));
    }

    @Test
    void emptyFirstNameInUpdateGives422() {
        registerMe();

        given().contentType("application/json").header("If-Match", "\"0\"")
                .body("""
                        {"firstName": ""}
                        """)
                .when().patch("/v1/users/me")
                .then().statusCode(422)
                .body("errors.pointer", hasItem("/firstName"));
    }

    @Test
    void emptyUpdateGives422() {
        registerMe();

        given().contentType("application/json").header("If-Match", "\"0\"")
                .body("{}")
                .when().patch("/v1/users/me")
                .then().statusCode(422)
                .contentType("application/problem+json")
                .body("errors.pointer", hasItem(""));
    }

    @Test
    void updateBeforeRegisteringGives404() {
        rename("\"0\"").then().statusCode(404);
    }

    // ---- invalid request bodies ----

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

    @Test
    void managerGives422() {
        given().contentType("application/json")
                .body(newUser(me + "@sporthub.si", "MANAGER"))
                .when().post("/v1/users")
                .then().statusCode(422)
                .contentType("application/problem+json")
                .body("errors.pointer", hasItem("/role"));
    }

    @Test
    void unknownFieldGives422() {
        given().contentType("application/json")
                .body("""
                        {"email": "u@sporthub.si", "firstName": "Bor", "lastName": "Kos", "role": "STUDENT", "admin": true}
                        """)
                .when().post("/v1/users")
                .then().statusCode(422)
                .contentType("application/problem+json")
                .body("errors.pointer", hasItem("/admin"));
    }

    @Test
    void brokenJsonGives400() {
        given().contentType("application/json")
                .body("{\"email\": ")
                .when().post("/v1/users")
                .then().statusCode(400);
    }

    @Test
    void unknownPathStillGives404() {
        given().when().get("/v1/nothing-here").then().statusCode(404);
    }

    // ---- helpers ----

    private User registerMe() {
        return userService.register(me, me + "@sporthub.si", "Ana", "Novak", Role.TRAINER);
    }

    private io.restassured.response.Response rename(String ifMatch) {
        return given().contentType("application/json").header("If-Match", ifMatch)
                .body("""
                        {"firstName": "Anja"}
                        """)
                .when().patch("/v1/users/me");
    }

    private static String newUser(String email, String role) {
        return """
                {"email": "%s", "firstName": "Bor", "lastName": "Kos", "role": "%s"}
                """.formatted(email, role);
    }

    /** These rows stay in the test database, so every test uses a new id and email. */
    private User registerAna() {
        UUID id = UUID.randomUUID();
        return userService.register(id, id + "@sporthub.si", "Ana", "Novak", Role.TRAINER);
    }
}
