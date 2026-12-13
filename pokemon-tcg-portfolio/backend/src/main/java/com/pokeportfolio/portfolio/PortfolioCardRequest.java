package com.pokeportfolio.portfolio;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PortfolioCardRequest(@NotBlank @Size(max = 120) String cardId, @Min(1) Integer quantity) {}
