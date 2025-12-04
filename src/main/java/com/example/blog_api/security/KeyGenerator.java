package com.example.blog_api.security;

import java.security.SecureRandom;
import java.util.Base64;

public class KeyGenerator {
    public static void main(String[] args) {
        // HS256 requires 256 bits, or 32 bytes (1 byte = 8 bits)
        SecureRandom secureRandom = new SecureRandom();
        byte[] key = new byte[32]; 
        secureRandom.nextBytes(key);
        
        // Output the Base64 representation for application.properties
        String base64Key = Base64.getEncoder().encodeToString(key);
        
        System.out.println("--- Your JWT Secret Key ---");
        System.out.println(base64Key);
        System.out.println("---------------------------");
    }
}