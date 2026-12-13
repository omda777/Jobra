package com.omda.jobra.auth.controller;


import com.omda.jobra.constants.AppConstants;
import com.omda.jobra.dto.LoginRequestDto;
import com.omda.jobra.dto.LoginResponseDto;
import com.omda.jobra.dto.RegisterRequestDto;
import com.omda.jobra.dto.UserDto;
import com.omda.jobra.entity.Company;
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
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.authentication.password.CompromisedPasswordDecision;
import org.springframework.security.core.Authentication;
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
    private final CompromisedPasswordChecker compromisedPasswordChecker;

    @PostMapping(value = "/login", version = "1.0")
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Valid LoginRequestDto loginRequestDto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequestDto.username(), loginRequestDto.password()));

            String jwtToken = jwtUtil.jwtToken(authentication);
            JobraUser jobraUser = jobraUserRepository.findByEmail(loginRequestDto.username());

            return ResponseEntity.ok(new LoginResponseDto("Login successful", toUserDto(jobraUser), jwtToken));
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(401)
                    .body(new LoginResponseDto("Invalid username or password", null, null));
        }
    }

    @PostMapping(value = "/register" , version = "1.0")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequestDto registerRequestDto) {
        CompromisedPasswordDecision decision = compromisedPasswordChecker.check(registerRequestDto.password());
        if(decision.isCompromised()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("password" , "you should use strong password"));
        }
        Optional<JobraUser> existingUser = jobraUserRepository
                .findByEmailOrMobileNumber(registerRequestDto.email(), registerRequestDto.mobileNumber());

        if(existingUser.isPresent()) {
            Map<String, String> errors = new HashMap<>();
            if(existingUser.get().getEmail().equalsIgnoreCase(registerRequestDto.email())) {
                errors.put("email", "Email is already in use");
            }
            if(registerRequestDto.mobileNumber().equals(existingUser.get().getMobileNumber())) {
                errors.put("mobileNumber", "Mobile number is already in use");
            }
            if(errors.isEmpty()) {
                errors.put("account", "An account with these details already exists");
            }
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errors);
        }

        // Seeded roles are ROLE_JOB_SEEKER / ROLE_EMPLOYER / ROLE_ADMIN.
        // "USER" does not exist in the roles table and made every registration fail on save.
        Role role = roleRepository.findByName(AppConstants.DEFAULT_USER_ROLE);
        if(role == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Default role " + AppConstants.DEFAULT_USER_ROLE + " is not configured"));
        }

        JobraUser jobraUser = new JobraUser();
        BeanUtils.copyProperties(registerRequestDto, jobraUser);
        String hashedPassword = passwordEncoder.encode(registerRequestDto.password());
        jobraUser.setPasswordHash(hashedPassword);
        jobraUser.setRole(role);
        jobraUserRepository.save(jobraUser);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    private UserDto toUserDto(JobraUser jobraUser) {
        if (jobraUser == null) {
            return null;
        }

        UserDto user = new UserDto();
        user.setUserId(jobraUser.getId());
        user.setName(jobraUser.getName());
        user.setEmail(jobraUser.getEmail());
        user.setMobileNumber(jobraUser.getMobileNumber());
        user.setCreatedAt(jobraUser.getCreatedAt());

        if (jobraUser.getRole() != null) {
            user.setRole(jobraUser.getRole().getName());
        }

        Company company = jobraUser.getCompany();
        if (company != null) {
            user.setCompanyId(company.getId());
            user.setCompanyName(company.getName());
        }

        return user;
    }
}
