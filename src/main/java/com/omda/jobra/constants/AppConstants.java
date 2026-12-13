package com.omda.jobra.constants;

public class AppConstants {

    private AppConstants() {
        throw new AssertionError("Utility class cannot be instantiated");
    }

    public static final String JWT_SECRET_KEY = "JWT_SECRET_KEY";
    public static final String JWT_SECRET_KEY_DEFAULT = "Vz2Disnnxv2A2bpWtJiGnf1fFaruDkiHlxVBWIVwu5A=";

    public static final String DEFAULT_USER_ROLE = "ROLE_JOB_SEEKER";
}
