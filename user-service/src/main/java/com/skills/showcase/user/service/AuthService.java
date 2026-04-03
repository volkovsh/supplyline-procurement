package com.skills.showcase.user.service;

import com.skills.showcase.user.domain.AppUser;
import com.skills.showcase.user.dto.TokenResponse;
import com.skills.showcase.user.security.JwtService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public Optional<TokenResponse> login(String email, String rawPassword) {
        return userService
                .findEntityByEmail(email)
                .filter(u -> passwordEncoder.matches(rawPassword, u.getPasswordHash()))
                .map(u -> new TokenResponse(jwtService.createToken(u.getEmail(), u.getRole()), "Bearer"));
    }
}
