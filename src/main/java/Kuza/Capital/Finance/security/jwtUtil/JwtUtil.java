package Kuza.Capital.Finance.security.jwtUtil;

import Kuza.Capital.Finance.common.auth.entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
@AllArgsConstructor
public class JwtUtil {

    private final String SECRET_KEY =
            "CW4XAMzsfGInhHYOgCDj1tQToNbfc3SGwHw602yibCSDed63F3pQWcpw6ogFkrTyvkL/hOpiRJuEOPG0mYSSRA==";

    private final Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET_KEY));

    private final long JWT_EXPIRATION = 1000L * 60 * 60 * 24;

    public String generateToken(UserDetails userDetails, String userType) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", userType);
        return createToken(claims, userDetails.getUsername(), userType);
    }

    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getUserType().name());
        return createToken(claims, user.getEmail(), user.getUserType().name());
    }

    public String generateTokenForUserEntity(User user) {
        Map<String, Object> claims = new HashMap<>();

        claims.put("role", user.getUserType().name());
        claims.put("userId", user.getId());
        claims.put("userEntityId", user.getId());
        claims.put("subRole", user.getSubRole() != null ? user.getSubRole().name() : null);
        claims.put("entityType", user.getEntityType().name());


        return createToken(claims, user.getEmail(), user.getUserType().name());
    }

    private String createToken(Map<String, Object> claims, String subject, String userType) {
        long expirationTime = userType.equals("ENTITY")
                ? 1000L * 60 * 60 * 24 * 360
                : JWT_EXPIRATION;

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(extractAllClaims(token));
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        return extractUsername(token).equals(userDetails.getUsername())
                && !isTokenExpired(token);
    }

    public String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    public Long extractUserId(HttpServletRequest request) {
        String token = resolveToken(request);
        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }
}
