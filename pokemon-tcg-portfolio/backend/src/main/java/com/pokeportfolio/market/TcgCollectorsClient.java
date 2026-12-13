package com.pokeportfolio.market;

import java.util.List;

public interface TcgCollectorsClient {
  List<MarketSale> latestSales(String cardId);
  List<CatalogCard> searchCatalog(String query);
}
