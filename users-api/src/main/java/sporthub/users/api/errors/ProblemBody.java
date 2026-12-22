package sporthub.users.api.errors;

/** The JSON we send back for every error (RFC 9457 Problem Details). */
record ProblemBody(String type, String title, int status, String detail) {
}
