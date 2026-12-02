package com.victorgabriel.eventos.shared.security;

import com.victorgabriel.eventos.modules.customers.dto.JWTToken;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collections;

public class TokenConfig {

    // Definido na inicializacao por JwtSecretConfig, a partir de security.jwt.secret (variavel JWT_SECRET)
    private static volatile String secretKey;

    static void setSecretKey(String secret) {
        secretKey = secret;
    }

    private static byte[] secretBytes() {
        if (secretKey == null) throw new IllegalStateException("JWT secret not configured");
        return secretKey.getBytes(StandardCharsets.UTF_8);
    }

    public static JWTToken encode(TokenInfo tokenInfo) {
        Key key = Keys.hmacShaKeyFor(secretBytes());

        String jwt = Jwts.builder()
                        .setSubject(tokenInfo.getSubject())  // passar usuario por email
                        .setIssuer("EVENTS_APP")  // passar quem é o emissor
                        .setExpiration(tokenInfo.getExpiresIn())  // Definir tempo de expiraçao
                        .signWith(key, SignatureAlgorithm.HS256)   // passar uma assinatura
                        .compact();

        return new JWTToken("Bearer " + jwt);
    }

    public static Authentication decode(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) return null;
        token = token.substring("Bearer ".length()).trim();

        try {
            Jws<Claims> claims = Jwts
                    .parserBuilder()
                    .setSigningKey(secretBytes())
                    .build().parseClaimsJws(token);

            String subject = claims.getBody().getSubject();
            return new UsernamePasswordAuthenticationToken(subject, null, Collections.emptyList());
        } catch (JwtException | IllegalArgumentException e) {
            // token malformado, assinatura invalida, expirado ou vazio
            return null;
        }
    }
}
