package com.pokeportfolio.market;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MockTcgCollectorsClient implements TcgCollectorsClient {
  public List<MarketSale> latestSales(String id) { return List.of(new MarketSale(id, BigDecimal.ZERO, "EUR", "unconfigured")); }
  public List<CatalogCard> searchCatalog(String query) { return List.of(); }
}
