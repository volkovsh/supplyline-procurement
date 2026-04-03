package com.skills.showcase.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.skills.showcase.user.domain.AppUser;
import com.skills.showcase.user.dto.UserResponseDto;
import com.skills.showcase.user.mapper.UserMapper;
import com.skills.showcase.user.mapper.UserMapperImpl;
import com.skills.showcase.user.repo.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserMapper userMapper = new UserMapperImpl();
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, userMapper, passwordEncoder);
    }

    @Test
    void register_savesUser() {
        when(userRepository.findByEmailIgnoreCase("a@b.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password12")).thenReturn("hash");
        when(userRepository.save(any(AppUser.class)))
                .thenAnswer(inv -> {
                    AppUser u = inv.getArgument(0);
                    u.setId(5L);
                    return u;
                });

        UserResponseDto dto = userService.register("a@b.com", "password12", "A");

        assertThat(dto.getId()).isEqualTo(5L);
        assertThat(dto.getEmail()).isEqualTo("a@b.com");
        ArgumentCaptor<AppUser> cap = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(cap.capture());
        assertThat(cap.getValue().getPasswordHash()).isEqualTo("hash");
    }

    @Test
    void register_duplicateEmail_throws() {
        when(userRepository.findByEmailIgnoreCase("x@y.com"))
                .thenReturn(Optional.of(AppUser.builder().id(1L).build()));

        assertThatThrownBy(() -> userService.register("x@y.com", "password12", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void groupAllByRole_usesStreamsAndMap() {
        List<AppUser> users = List.of(
                user(1L, "a@x.com", "ADMIN"),
                user(2L, "b@x.com", "USER"),
                user(3L, "c@x.com", "USER"));
        when(userRepository.findAll()).thenReturn(users);

        Map<String, List<UserResponseDto>> map = userService.groupAllByRole();

        assertThat(map).containsKeys("ADMIN", "USER");
        assertThat(map.get("USER")).hasSize(2);
    }

    private static AppUser user(Long id, String email, String role) {
        return AppUser.builder()
                .id(id)
                .email(email)
                .passwordHash("h")
                .role(role)
                .displayName(email)
                .createdAt(Instant.parse("2024-01-01T00:00:00Z"))
                .build();
    }
}
