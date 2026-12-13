package com.pokeportfolio.portfolio;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/portfolios/{portfolioId}/cards")
public class PortfolioCardController {
  private final PortfolioCardService service;

  public PortfolioCardController(PortfolioCardService service) { this.service = service; }

  private Long user(Authentication a) { return Long.valueOf(a.getName()); }

  @PostMapping
  public ResponseEntity<PortfolioCardResponse> addCard(
      @PathVariable Long portfolioId,
      @Valid @RequestBody PortfolioCardRequest request,
      Authentication a) {
    return ResponseEntity.status(201).body(service.addCard(portfolioId, request.cardId(), request.quantity(), user(a)));
  }

  @GetMapping
  public List<PortfolioCardResponse> listCards(
      @PathVariable Long portfolioId,
      Authentication a) {
    return service.listCards(portfolioId, user(a));
  }

  @DeleteMapping("/{cardId}")
  @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
  public void removeCard(
      @PathVariable Long portfolioId,
      @PathVariable String cardId,
      Authentication a) {
    service.removeCard(portfolioId, cardId, user(a));
  }
}
