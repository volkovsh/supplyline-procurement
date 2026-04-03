package com.skills.showcase.user.dto;

import lombok.Value;

@Value
public class TokenResponse {
    String token;
    String type;
}
