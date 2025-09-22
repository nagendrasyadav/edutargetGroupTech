package com.edutarget.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final Key key;
    @Getter
    private final long validityInSeconds;

    public JwtTokenProvider(@Value("${edutarget.jwt.secret}") String secret,
                            @Value("${edutarget.jwt.validity-seconds:86400}") long validitySeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.validityInSeconds = validitySeconds;
    }

    public String createToken(String username, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + validityInSeconds * 1000);
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public String getUsername(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

    public long getExpiryEpochMilli(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
        Date exp = claims.getExpiration();
        return (exp == null) ? System.currentTimeMillis() : exp.getTime();
    }

}
