package com.example.gestionstock.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    public static String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt(12));
    }

    public static boolean verify(String plain, String hash) {
        if (hash == null || hash.isEmpty()) return false;
        return BCrypt.checkpw(plain, hash);
    }

    // Helper: run to print a hashed password
    public static void main(String[] args) {
        String pass = args.length > 0 ? args[0] : "admin123";
        System.out.println(hash(pass));
    }
}