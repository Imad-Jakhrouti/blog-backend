package io.novelis.blogplatform.common.consts;

public final class ApiConstants {

    private ApiConstants() {
        // empecher l'instanctiation
        throw new IllegalStateException("Utility class");
    }

    public static final String API_BASE = "/api";
    public static final String API_VERSION = "/v1";

    public static final String ARTICLES = API_BASE + API_VERSION + "/articles";
    public static final String USERS = API_BASE + API_VERSION + "/users";

}
