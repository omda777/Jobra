package com.omda.jobra.auth.controller;


import com.omda.jobra.dto.LoginRequestDto;
import com.omda.jobra.dto.LoginResponseDto;
import com.omda.jobra.dto.UserDto;
import com.omda.jobra.security.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping(value = "/login", version = "1.0")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginRequestDto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequestDto.username(), loginRequestDto.password()));

            String jwtToken = jwtUtil.jwtToken(authentication);
            UserDto user = new UserDto();

            return ResponseEntity.ok(new LoginResponseDto("Login successful", user, jwtToken));
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(401)
                    .body(new LoginResponseDto("Invalid username or password", null, null));
        }
    }
}
