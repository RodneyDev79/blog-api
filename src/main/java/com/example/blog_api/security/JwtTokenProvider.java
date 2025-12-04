package com.example.blog_api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenProvider {
	
	// Inject properties from application.properties
	@Value("${jwt.secret}")
	private String jwtSecret;
	
	@Value("${jwt.expiration-milliseconds}")
	private long jwtExpirationDate;
	
	// --- Helper Method: Get Signing Key ---
    // This method is defined first to ensure it's available for the methods that call it.
	private Key key() {
		// Decodes the Base64 secret string into a secure key byte array
		return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));	
	}
	
	// --- 1. Generate Token (Called upon successful login) ---
	public String generateToken(Authentication authentication) {
		String username = authentication.getName();
		
		Date currentDate = new Date();
		Date expireDate = new Date(currentDate.getTime() + jwtExpirationDate);
		
		// Builds the JWT token with the user's identity, issuance date, and expiry
		String token = Jwts.builder()
				.setSubject(username)
				.setIssuedAt(new Date())
				.setExpiration(expireDate)
				.signWith(key(), SignatureAlgorithm.HS256)
				.compact();
		return token;
	}	
	
	// --- 2. Get Username from Token (Used by the JWT Filter) ---
	public String getUsername(String token) {
		// Parses the token and extracts the claims (data payload)
		Claims claims = Jwts.parserBuilder()
				.setSigningKey(key())
				.build()
				.parseClaimsJws(token)
				.getBody();
		return claims.getSubject();
	}
	
	// --- 3. Validate Token (Used by the JWT Filter) ---
	public boolean validateToken(String token) {
		try {
			// Attempt to parse the token using the signing key. If successful, it's valid.
			Jwts.parserBuilder()
				.setSigningKey(key())
				.build()
				.parse(token);
			return true;
		} catch (MalformedJwtException e) {
            System.out.println("Invalid JWT token: " + e.getMessage());
        } catch (ExpiredJwtException e) {
            System.out.println("Expired JWT token: " + e.getMessage());
        } catch (UnsupportedJwtException e) {
            System.out.println("Unsupported JWT token: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("JWT claims string is empty: " + e.getMessage());
        }
        return false;
			
		}
}
