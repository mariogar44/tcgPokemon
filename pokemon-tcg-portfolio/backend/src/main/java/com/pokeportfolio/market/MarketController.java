package com.pokeportfolio.market;

import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/market")
@Validated
public class MarketController {
  private final TcgCollectorsClient client;
  public MarketController(TcgCollectorsClient client) { this.client = client; }
  @GetMapping("/sales/{cardId}")
  @Cacheable(cacheNames = "sales", key = "#cardId")
  public List<MarketSale> sales(@PathVariable @Size(min = 1, max = 120) String cardId) { return client.latestSales(cardId); }
}
