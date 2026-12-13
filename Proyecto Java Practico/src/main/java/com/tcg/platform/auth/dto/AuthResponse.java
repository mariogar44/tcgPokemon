package com.tcg.platform.auth.dto;

import com.tcg.platform.auth.entity.Role;

public record AuthResponse(String token, String type, String username, Role role) {
}
