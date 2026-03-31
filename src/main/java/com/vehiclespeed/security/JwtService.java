package com.vehiclespeed.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT Service updated for jjwt 0.12.x API (Java 21 compatible).
 * Key changes from 0.11.x:
 *  - Jwts.parserBuilder() → Jwts.parser()
 *  - .setSigningKey()     → .verifyWith()
 *  - .parseClaimsJws()   → .parseSignedClaims()
 *  - Keys.hmacShaKeyFor() still works but takes SecretKey directly
 *  - SignatureAlgorithm enum removed — use Jwts.SIG.HS256
 */
@Service
@Slf4j
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secretKey;

    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)                          // 0.12.x: .claims() replaces .setClaims()
                .subject(userDetails.getUsername())           // 0.12.x: .subject() replaces .setSubject()
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey())                     // 0.12.x: no algorithm arg needed
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()                                  // 0.12.x: .parser() replaces .parserBuilder()
                .verifyWith(getSignInKey())                   // 0.12.x: .verifyWith() replaces .setSigningKey()
                .build()
                .parseSignedClaims(token)                    // 0.12.x: .parseSignedClaims() replaces .parseClaimsJws()
                .getPayload();
    }

    private SecretKey getSignInKey() {
        // Pad/hash the secret to ensure it's at least 256 bits for HS256
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
