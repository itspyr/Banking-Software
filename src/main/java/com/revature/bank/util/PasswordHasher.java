package com.revature.bank.util;
import org.mindrot.jbcrypt.BCrypt;


public class PasswordHasher {
    private static final int COST = 12;
    private PasswordHasher() {

    }
    public static String hash(String plain) {
        if (plain == null || plain.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        return BCrypt.hashpw(plain, BCrypt.gensalt(COST));
    }

    public static boolean matches(String plain, String storedHash) {
        if (plain == null || storedHash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plain, storedHash);
        } catch (IllegalArgumentException e) {
            return false; // stored val isnt a real bcrypt hash
        }
    }

}
