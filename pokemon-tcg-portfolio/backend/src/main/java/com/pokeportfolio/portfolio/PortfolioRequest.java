package com.pokeportfolio.portfolio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PortfolioRequest(@NotBlank @Size(max = 80) String name) {}
