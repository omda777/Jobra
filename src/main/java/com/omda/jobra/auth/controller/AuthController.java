package com.omda.jobra.auth.controller;


import com.omda.jobra.dto.LoginRequestDto;
import com.omda.jobra.dto.LoginResponseDto;
import com.omda.jobra.dto.RegisterRequestDto;
import com.omda.jobra.dto.UserDto;
import com.omda.jobra.entity.JobraUser;
import com.omda.jobra.entity.Role;
import com.omda.jobra.repository.JobraUserRepository;
import com.omda.jobra.repository.RoleRepository;
import com.omda.jobra.security.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final JobraUserRepository jobraUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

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

    @PostMapping(value = "/register" , version = "1.0")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequestDto registerRequestDto) {
        Optional<JobraUser> existingUser = jobraUserRepository.findByEmailOrMobileNumber(registerRequestDto.email(), registerRequestDto.mobileNumber());

        if(existingUser.isPresent()) {
            Map<String, String> errors = new HashMap<>();
            if(existingUser.get().getEmail().equals(registerRequestDto.email())) {
                errors.put("email", "Email is already in use");
            }
            if(existingUser.get().getMobileNumber().equals(registerRequestDto.mobileNumber())) {
                errors.put("mobileNumber", "Mobile number is already in use");
            }
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errors);
        }

        JobraUser jobraUser = new JobraUser();
        BeanUtils.copyProperties(registerRequestDto, jobraUser);
        String hashedPassword = passwordEncoder.encode(registerRequestDto.password());
        jobraUser.setPasswordHash(hashedPassword);
        Role role = roleRepository.findByName("USER");
        jobraUser.setRole(role);
        jobraUserRepository.save(jobraUser);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }



}
