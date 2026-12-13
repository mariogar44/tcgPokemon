package com.pokeportfolio.market;

import java.math.BigDecimal;

public record CatalogCard(
  String id,
  String name,
  String set,
  String number,
  String rarity,
  String imageUrl,
  BigDecimal marketPrice,
  Double trend
) {}
