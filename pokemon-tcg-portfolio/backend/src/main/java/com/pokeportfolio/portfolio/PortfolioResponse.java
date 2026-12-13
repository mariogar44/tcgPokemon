package com.pokeportfolio.portfolio;

import java.time.Instant;

public record PortfolioResponse(Long id, String name, Instant createdAt) {}
