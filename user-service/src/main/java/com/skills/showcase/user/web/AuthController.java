package com.skills.showcase.user.web;

import com.skills.showcase.user.dto.LoginRequest;
import com.skills.showcase.user.dto.RegisterRequest;
import com.skills.showcase.user.dto.TokenResponse;
import com.skills.showcase.user.dto.UserResponseDto;
import com.skills.showcase.user.messaging.UserCreatedPublisher;
import com.skills.showcase.user.service.AuthService;
import com.skills.showcase.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Сессия", description = "Регистрация сотрудника и получение JWT")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    private final UserCreatedPublisher userCreatedPublisher;

    @PostMapping("/register")
    @Operation(summary = "Регистрация участника (событие в RabbitMQ для CRM / онбординга)")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody RegisterRequest request) {
        UserResponseDto dto = userService.register(request.getEmail(), request.getPassword(), request.getDisplayName());
        userCreatedPublisher.publish(dto);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/login")
    @Operation(summary = "Вход, выдача JWT")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return authService
                .login(request.getEmail(), request.getPassword())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(401).build());
    }
}
