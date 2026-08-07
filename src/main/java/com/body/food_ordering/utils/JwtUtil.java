package com.body.food_ordering.utils;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
@ConfigurationProperties(prefix = "filter")
@Data
public class JwtUtil {
    private String secretKey;
    private Long expireTime;

    public SecretKey getSecretKey() {
        byte[] key = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(key);
    }
    public String generateToken(String email, String role, List<String> authorities) {
        return Jwts.builder()
                .subject(email)
                .claim("role",role)
                .claim("authorities",authorities)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+expireTime))
                .signWith(getSecretKey())
                .compact();
    }

    public boolean validateToken(String token){
        try{
            extractPayload(token);
            return true;
        }catch (Exception e){
            log.error(e.getMessage());
            return false;
        }
    }

    public String getEmail(String token){
        return extractPayload(token).getSubject();
    }

    public String getRole(String token){
        return extractPayload(token).get("role",String.class);
    }

    public List<String> getPermission(String token){
        return extractPayload(token).get("authorities",List.class);
    }
    public Claims extractPayload(String token){
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
