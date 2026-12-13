package com.omda.jobra.security.util;

import com.omda.jobra.constants.AppConstants;
import com.omda.jobra.entity.JobraUser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final Environment env;

    public SecretKey getSecretKey() {
        String secret = env.getProperty(AppConstants.JWT_SECRET_KEY, AppConstants.JWT_SECRET_KEY_DEFAULT);
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public String jwtToken(Authentication authentication) {
        String roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        return Jwts.builder()
                .issuer("jobra")
                .subject("jwtToken")
                .claim("username", resolveUsername(authentication))
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + 1000 * 60 * 60 * 24)) // one day
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * The principal is not always Spring Security's {@link UserDetails}: the database backed
     * authentication provider returns a {@link JobraUser} entity. Resolve the username without
     * assuming a concrete principal type.
     */
    private String resolveUsername(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof JobraUser jobraUser) {
            return jobraUser.getEmail();
        }
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        return authentication.getName();
    }
}
