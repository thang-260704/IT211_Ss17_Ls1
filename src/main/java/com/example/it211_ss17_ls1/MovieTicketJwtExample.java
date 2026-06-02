package com.example.it211_ss17_ls1;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MovieTicketJwtExample {

    public static void main(String[] args) {

        SecretKey key = Keys.hmacShaKeyFor(
                "my-super-secret-key-for-jwt-demo-256-bit".getBytes()
        );

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", 123L);
        claims.put("roles", "USER");

        Date now = new Date();
        Date expiration = new Date(
                now.getTime() + 3600 * 1000
        );

        String jwtToken = Jwts.builder()
                .claims(claims)
                .subject("user@movieticket.com")
                .issuedAt(now)
                .expiration(expiration)
                .signWith(key)
                .compact();

        System.out.println("Generated JWT: " + jwtToken);

        try {
            Claims body = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(jwtToken)
                    .getPayload();

            String subject = body.getSubject();
            Long userId = body.get("userId", Long.class);
            String roles = body.get("roles", String.class);

            System.out.println("JWT is valid and verified!");
            System.out.println("Subject: " + subject);
            System.out.println("User ID: " + userId);
            System.out.println("Roles: " + roles);

        } catch (Exception e) {
            System.err.println("Invalid JWT: " + e.getMessage());
        }
    }
}