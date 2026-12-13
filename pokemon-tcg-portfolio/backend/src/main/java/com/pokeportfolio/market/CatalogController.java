package com.pokeportfolio.market;

import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalog")
@Validated
public class CatalogController {
  private final TcgCollectorsClient client;
  public CatalogController(TcgCollectorsClient client) { this.client = client; }

  @GetMapping("/search")
  @Cacheable(cacheNames = "catalog", key = "#q")
  public List<CatalogCard> search(@RequestParam @Size(min = 1, max = 100) String q) {
    return client.searchCatalog(q.trim());
  }
}
