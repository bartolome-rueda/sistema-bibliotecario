package com.proyecto.biblioteca.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private static final String SECRET =
            "Biblioteca2026SecretKeyParaJWTProyectoTallerUno";

    private static final long EXPIRATION = 1000 * 60 * 60; // 1 hora

    private final SecretKey key;

    public JwtService() {

        this.key = Keys.hmacShaKeyFor(
                SECRET.getBytes(StandardCharsets.UTF_8)
        );
    }
    public String generarToken(
            String login,
            Integer codper) {

        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + EXPIRATION);

        return Jwts.builder()
                .subject(login)
                .claim("codper", codper)
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(key)
                .compact();
    }
    public String obtenerLogin(String token) {
        return obtenerClaims(token)
                .getSubject();
    }
    public boolean validarToken(String token) {

        try {
            obtenerClaims(token);
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    private Claims obtenerClaims(String token) {

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}