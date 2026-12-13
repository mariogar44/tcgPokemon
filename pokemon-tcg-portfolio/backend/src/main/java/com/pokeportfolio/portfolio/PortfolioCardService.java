package com.pokeportfolio.portfolio;

import com.pokeportfolio.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PortfolioCardService {
  private final PortfolioCardRepository cardRepo;
  private final PortfolioRepository portfolioRepo;

  public PortfolioCardService(PortfolioCardRepository cardRepo, PortfolioRepository portfolioRepo) {
    this.cardRepo = cardRepo;
    this.portfolioRepo = portfolioRepo;
  }

  @Transactional
  public PortfolioCardResponse addCard(Long portfolioId, String cardId, Integer quantity, Long userId) {
    var portfolio = portfolioRepo.findByIdAndUserId(portfolioId, userId)
        .orElseThrow(() -> new ResourceNotFoundException("portfolio", portfolioId));
    var existing = cardRepo.findByPortfolioIdAndCardId(portfolioId, cardId);
    PortfolioCard card;
    if (existing.isPresent()) {
      card = existing.get();
      card.setQuantity(card.getQuantity() + quantity);
    } else {
      card = new PortfolioCard(portfolioId, cardId, quantity);
    }
    return out(cardRepo.save(card));
  }

  @Transactional(readOnly = true)
  public List<PortfolioCardResponse> listCards(Long portfolioId, Long userId) {
    portfolioRepo.findByIdAndUserId(portfolioId, userId)
        .orElseThrow(() -> new ResourceNotFoundException("portfolio", portfolioId));
    return cardRepo.findAllByPortfolioIdOrderByCreatedAtDesc(portfolioId).stream().map(this::out).toList();
  }

  @Transactional
  public void removeCard(Long portfolioId, String cardId, Long userId) {
    portfolioRepo.findByIdAndUserId(portfolioId, userId)
        .orElseThrow(() -> new ResourceNotFoundException("portfolio", portfolioId));
    var card = cardRepo.findByPortfolioIdAndCardId(portfolioId, cardId)
        .orElseThrow(() -> new ResourceNotFoundException("card", cardId));
    cardRepo.delete(card);
  }

  private PortfolioCardResponse out(PortfolioCard c) {
    return new PortfolioCardResponse(c.getId(), c.getCardId(), c.getQuantity(), c.getCreatedAt());
  }
}
