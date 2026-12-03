package com.omda.jobra.security.util;

import com.omda.jobra.constants.AppConstants;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final Environment env;
    public String jwtToken(Authentication authentication){
        String jwtToken ;

        String secret = env.getProperty(AppConstants.JWT_SECRET_KEY , AppConstants.JWT_SECRET_KEY_DEFAULT);
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        SecretKey secretKey = Keys.hmacShaKeyFor(keyBytes);

        User fetchedUser = (User) authentication.getPrincipal();
        jwtToken = Jwts.builder().issuer("jobra").subject("jwtToken")
                .claim("username" , fetchedUser.getUsername())
                .claim("roles", fetchedUser.getAuthorities()
                        .stream().map(GrantedAuthority::getAuthority)
                        .collect(Collectors.joining(",")))
                .issuedAt(new Date())
                .expiration(new Date( new Date().getTime() + 1000 * 60 * 60 * 24 )) // one day
                .signWith(secretKey).compact();

        return  jwtToken;
    }
}
