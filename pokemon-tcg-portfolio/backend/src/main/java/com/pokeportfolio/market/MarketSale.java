package com.pokeportfolio.market;

import java.math.BigDecimal;

public record MarketSale(String cardId, BigDecimal price, String currency, String source) {}
