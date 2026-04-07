package com.dubey.securefileapi.dto;

public record AuthResponse(
        String token,
        String type
) {}
