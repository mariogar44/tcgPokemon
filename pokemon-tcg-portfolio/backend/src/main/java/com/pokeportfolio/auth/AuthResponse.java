package com.pokeportfolio.auth;

public record AuthResponse(String token, Long userId, String email) {}
