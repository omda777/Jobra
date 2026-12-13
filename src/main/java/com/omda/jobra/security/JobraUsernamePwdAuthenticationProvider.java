package com.omda.jobra.security;

import com.omda.jobra.entity.JobraUser;
import com.omda.jobra.repository.JobraUserRepository;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@AllArgsConstructor
public class JobraUsernamePwdAuthenticationProvider implements AuthenticationProvider {
    private final JobraUserRepository jobraUserRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public @Nullable Authentication authenticate(Authentication authentication) throws AuthenticationException {
       String email = (String) authentication.getPrincipal();
       String password = (String) authentication.getCredentials();

       JobraUser jobraUser = jobraUserRepository.findByEmail(email);
       if(null == jobraUser){
           throw new UsernameNotFoundException("User not found with email: " + email);
       }

      List<GrantedAuthority> grantedAuthorities = List.of(new SimpleGrantedAuthority(jobraUser.getRole().getName()));

      if(passwordEncoder.matches(password, jobraUser.getPasswordHash())) {
          return new UsernamePasswordAuthenticationToken(jobraUser, null, grantedAuthorities);
      }
      else{
          throw new BadCredentialsException("Invalid password");
      }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return (UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication));
    }
}
