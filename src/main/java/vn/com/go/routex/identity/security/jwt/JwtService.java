package vn.com.go.routex.identity.security.jwt;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

public class JwtService {

    public static final String CLAIM_TYPE = "type"; // new spec
    public static final String CLAIM_TOKEN_TYPE = "tokenType"; // legacy spec
    public static final String CLAIM_EMAIL = "email";

    private final SecretKey secretKey;
    private final JwtProperties jwtProperties;


    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes());
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .requireIssuer(jwtProperties.getIssuer())
                .verifyWith(secretKey)
                .requireAudience(jwtProperties.getAudience())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(jwtProperties.getIssuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Backward-compatible token type extractor:
     * - prefer legacy claim {@code tokenType}
     * - fallback to new claim {@code type}
     */
    public String extractTokenType(String token) {
        return extractTokenType(extractAllClaims(token));
    }

    /**
     * Backward-compatible token type extractor:
     * - prefer legacy claim {@code tokenType}
     * - fallback to new claim {@code type}
     */
    public String extractTokenType(Claims claims) {
        String legacy = claims.get(CLAIM_TOKEN_TYPE, String.class);
        if (!isBlank(legacy)) {
            return legacy;
        }
        return claims.get(CLAIM_TYPE, String.class);
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).get(CLAIM_EMAIL, String.class);
    }

    public String extractUserId(String token) {
        return extractAllClaims(token).getSubject();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
