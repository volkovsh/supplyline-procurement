package com.skills.showcase.user.service;

import com.skills.showcase.user.domain.AppUser;
import com.skills.showcase.user.dto.UserResponseDto;
import com.skills.showcase.user.mapper.UserMapper;
import com.skills.showcase.user.repo.UserRepository;
import com.skills.showcase.user.repo.UserSpecifications;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @CachePut(value = "users", key = "#result.id")
    public UserResponseDto register(String email, String rawPassword, String displayName) {
        Optional<AppUser> existing = userRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        AppUser user = AppUser.builder()
                .email(email.toLowerCase())
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role("USER")
                .displayName(Optional.ofNullable(displayName).orElse(email))
                .createdAt(Instant.now())
                .build();
        AppUser saved = userRepository.save(user);
        log.info("Registered member id={}", saved.getId());
        return userMapper.toDto(saved);
    }

    @Cacheable(value = "users", key = "#id")
    @Transactional(readOnly = true)
    public Optional<UserResponseDto> findById(Long id) {
        log.debug("Loading user from database id={}", id);
        return userRepository.findById(id).map(userMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> search(String emailFragment, String role) {
        Specification<AppUser> spec = Specification.where(UserSpecifications.emailContains(emailFragment))
                .and(UserSpecifications.hasRole(role));
        return userRepository.findAll(spec).stream()
                .map(userMapper::toDto)
                .sorted(Comparator.comparing(UserResponseDto::getEmail))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> findByEmailDomain(String domain) {
        return userRepository.findByEmailDomain(domain).stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, List<UserResponseDto>> groupAllByRole() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .collect(Collectors.groupingBy(UserResponseDto::getRole, Collectors.toList()));
    }

    public Optional<AppUser> findEntityByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }
}
