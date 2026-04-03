package com.skills.showcase.user.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserResponseDto {
    Long id;
    String email;
    String role;
    String displayName;
    Instant createdAt;
}
