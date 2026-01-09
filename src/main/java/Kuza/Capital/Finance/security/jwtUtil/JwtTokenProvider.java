package Kuza.Capital.Finance.security.jwtUtil;


import Kuza.Capital.Finance.security.configuration.TokenDecoder;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.function.Consumer;

@Component
public class JwtTokenProvider implements TokenDecoder {

    @Value("${JWT_SECRET:d9c032cca8d7b1717da13543873395cc83fec855cb26350a3da3f39766847a9ad5eb329b7a192aebdd037f5c81341ee70a588985d0eb8c7e92add8e3b10df914}")
    private String secret;

    private static final long DEFAULT_EXPIRATION = 1000L * 60 * 60 * 12;
    private static final long CUSTOMER_ACCESS_EXPIRATION = 1000L * 60 * 60 * 24 * 30 * 12;
    private static final long CUSTOMER_REFRESH_EXPIRATION = 1000L * 60 * 60 * 24 * 30;

    public String generateToken(UserDetails user) {
        return buildToken(user.getUsername(), DEFAULT_EXPIRATION, c -> c.put("roles", user.getAuthorities()));
    }

    public String generateCustomerAccessToken(UserDetails user) {
        return buildToken(user.getUsername(), CUSTOMER_ACCESS_EXPIRATION, c -> c.put("roles", user.getAuthorities()));
    }

    public String generateCustomerRefreshToken(UserDetails user) {
        return buildToken(user.getUsername(), CUSTOMER_REFRESH_EXPIRATION, c -> {
        });
    }

    private String buildToken(String subject, long ttlMillis, Consumer<Claims> configurer) {
        Date now = new Date();
        Claims claims = Jwts.claims().setSubject(subject);
        configurer.accept(claims);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + ttlMillis))
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public boolean validateToken(String token, UserDetails user) {
        Claims c = getClaims(token);
        return c.getSubject().equals(user.getUsername()) &&
                !c.getExpiration().before(new Date());
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

    public Long getUserId(String token) {
        Object uid = getClaims(token).get("uid");
        if (uid == null) return null;
        if (uid instanceof Long l) return l;
        if (uid instanceof Integer i) return i.longValue();
        if (uid instanceof String s) try {
            return Long.parseLong(s);
        } catch (NumberFormatException ignored) {
        }
        return null;
    }

    @Override
    public TokenUser decode(String token) {
        Long userId = getUserId(token);
        String email = extractUsername(token);
        return new TokenUser(userId, email);
    }
}