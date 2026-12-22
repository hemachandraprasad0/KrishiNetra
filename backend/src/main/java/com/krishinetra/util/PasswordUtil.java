package com.krishinetra.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Password utility. Demonstrates static methods and encapsulation of encoder.
 */
public final class PasswordUtil {
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private PasswordUtil() {
        // utility class - prevent instantiation
    }

    public static String hash(String rawPassword) {
        return ENCODER.encode(rawPassword);
    }

    public static boolean matches(String rawPassword, String hash) {
        return ENCODER.matches(rawPassword, hash);
    }
}
