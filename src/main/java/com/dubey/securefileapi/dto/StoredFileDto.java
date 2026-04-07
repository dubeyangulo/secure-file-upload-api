package com.dubey.securefileapi.dto;

import java.time.OffsetDateTime;

public record StoredFileDto(
        Long id,
        String originalFilename,
        String contentType,
        Long size,
        String ownerUsername,
        OffsetDateTime uploadedAt
) {}