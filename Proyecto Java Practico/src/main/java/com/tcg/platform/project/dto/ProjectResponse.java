package com.tcg.platform.project.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(
    Long id,
    String name,
    String description,
    String status,
    String ownerUsername,
    List<String> memberUsernames,
    LocalDateTime createdAt
) {
}
