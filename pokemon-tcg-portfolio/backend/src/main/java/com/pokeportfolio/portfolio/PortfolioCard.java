package com.pokeportfolio.portfolio;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "portfolio_card")
public class PortfolioCard {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(name = "portfolio_id", nullable = false) private Long portfolioId;
  @Column(name = "card_id", nullable = false, length = 120) private String cardId;
  @Column(nullable = false) private Integer quantity = 1;
  @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
  protected PortfolioCard() {}
  public PortfolioCard(Long portfolioId, String cardId, Integer quantity) {
    this.portfolioId = portfolioId;
    this.cardId = cardId;
    this.quantity = quantity;
  }
  public Long getId() { return id; }
  public Long getPortfolioId() { return portfolioId; }
  public String getCardId() { return cardId; }
  public Integer getQuantity() { return quantity; }
  public void setQuantity(Integer quantity) { this.quantity = quantity; }
  public Instant getCreatedAt() { return createdAt; }
}
