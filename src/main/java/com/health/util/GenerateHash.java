package com.health.util;

import org.mindrot.jbcrypt.BCrypt;

public class GenerateHash {
    public static void main(String[] args) {
        String hashed = BCrypt.hashpw("admin123", BCrypt.gensalt(12));
        System.out.println(hashed);
    }
}
