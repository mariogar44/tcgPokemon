package com.pokeportfolio.market;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MockTcgCollectorsClient implements TcgCollectorsClient {

  private static final List<CatalogCard> CARDS = List.of(
    new CatalogCard("base1-4", "Charizard", "Base Set", "4/102", "Rare Holo", "https://images.pokemontcg.io/base1/4.png", new BigDecimal("150.00"), 12.5),
    new CatalogCard("base1-1", "Alakazam", "Base Set", "1/102", "Rare Holo", "https://images.pokemontcg.io/base1/1.png", new BigDecimal("45.00"), -3.2),
    new CatalogCard("base1-13", "Blastoise", "Base Set", "13/102", "Rare Holo", "https://images.pokemontcg.io/base1/13.png", new BigDecimal("38.00"), 1.8),
    new CatalogCard("base1-15", "Venusaur", "Base Set", "15/102", "Rare Holo", "https://images.pokemontcg.io/base1/15.png", new BigDecimal("42.00"), 0.0),
    new CatalogCard("base1-2", "Pikachu", "Base Set", "2/102", "Rare", "https://images.pokemontcg.io/base1/2.png", new BigDecimal("25.00"), 5.4),
    new CatalogCard("base1-16", "Venusaur", "Base Set", "16/102", "Rare Holo", "https://images.pokemontcg.io/base1/16.png", new BigDecimal("55.00"), -1.1),
    new CatalogCard("fossil-1", "Aerodactyl", "Fossil", "1/62", "Rare Holo", "https://images.pokemontcg.io/fossil/1.png", new BigDecimal("30.00"), 8.7),
    new CatalogCard("jungle-2", "Nidoking", "Jungle", "2/64", "Rare Holo", "https://images.pokemontcg.io/jungle/2.png", new BigDecimal("22.00"), -4.5),
    new CatalogCard("base1-5", "Clefable", "Base Set", "5/102", "Rare", "https://images.pokemontcg.io/base1/5.png", new BigDecimal("12.00"), 2.3),
    new CatalogCard("base1-6", "Ninetales", "Base Set", "6/102", "Rare Holo", "https://images.pokemontcg.io/base1/6.png", new BigDecimal("28.00"), -0.9)
  );

  @Override
  public List<MarketSale> latestSales(String id) {
    var card = CARDS.stream().filter(c -> c.id().equals(id)).findFirst();
    BigDecimal price = card.map(CatalogCard::marketPrice).orElse(BigDecimal.ZERO);
    return List.of(
      new MarketSale(id, price, "USD", "mock"),
      new MarketSale(id, price.multiply(BigDecimal.valueOf(0.95)), "USD", "mock"),
      new MarketSale(id, price.multiply(BigDecimal.valueOf(1.05)), "USD", "mock")
    );
  }

  @Override
  public List<CatalogCard> searchCatalog(String query) {
    if (query == null || query.isBlank()) return CARDS;
    String q = query.toLowerCase();
    return CARDS.stream()
      .filter(c -> c.name().toLowerCase().contains(q) || c.set().toLowerCase().contains(q) || c.number().contains(q))
      .toList();
  }
}
