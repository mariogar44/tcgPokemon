package com.pokeportfolio.portfolio;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PortfolioCardRepository extends JpaRepository<PortfolioCard, Long> {
  List<PortfolioCard> findAllByPortfolioIdOrderByCreatedAtDesc(Long portfolioId);
  Optional<PortfolioCard> findByPortfolioIdAndCardId(Long portfolioId, String cardId);
  boolean existsByPortfolioIdAndCardId(Long portfolioId, String cardId);
}
