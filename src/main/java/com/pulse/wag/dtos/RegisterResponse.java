package com.pulse.wag.dtos;

import java.util.UUID;

// user/RegisterResponse.java
public record RegisterResponse(
        UUID userId,
        String username,
        String message
) {
}