package com.pokeportfolio.portfolio;

import java.time.Instant;

public record PortfolioCardResponse(Long id, String cardId, Integer quantity, Instant createdAt) {}
