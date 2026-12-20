package sporthub.users.api.errors;

import java.util.List;

/** Like ProblemBody, but with a list of every invalid field. */
record ValidationProblemBody(String type, String title, int status, String detail, List<FieldError> errors) {

    /** pointer says which field is wrong, e.g. "/email"; detail says what is wrong with it */
    record FieldError(String pointer, String detail) {
    }
}
