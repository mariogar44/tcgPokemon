import { CommonModule } from '@angular/common';
import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MarketSale } from '../../core/models/models';
import { MarketService } from '../../core/services/market.service';
@Component({ standalone: true, imports: [FormsModule, CommonModule, RouterLink], selector: 'app-market', template: `<div class="market-page"><header class="topbar"><div class="logo"><span>✦</span> pokéfolio</div><nav><a routerLink="/portfolio">Overview</a><a class="active">Market</a><a routerLink="/catalog">Catalog</a></nav><button class="ghost" (click)="logout()">Sign out</button></header><main class="content"><section class="section-heading"><div><p class="eyebrow">MARKET SALES</p><h2>Recent card sales</h2></div><input class="search" [(ngModel)]="cardId" (ngModelChange)="loadSales($event)" placeholder="Card ID (e.g. base1-4)"></section><section class="panel"><article class="sales-list"><article class="sale-row" *ngFor="let s of sales()"><span class="card-id">{{s.cardId}}</span><span class="price">{{s.price | currency:s.currency}}</span><span class="source">{{s.source}}</span></article><article class="sale-row empty" *ngIf="sales().length === 0"><span>No sales data. Enter a card ID above.</span></article></article></section><p class="error" *ngIf="error()">{{ error() }}</p></main></div>` })
export class MarketComponent {
  cardId = '';
  sales = signal<MarketSale[]>([]);
  error = signal('');
  constructor(private readonly market: MarketService, private readonly router: Router) {}
  loadSales(id: string): void {
    const cid = id.trim();
    if (!cid) { this.sales.set([]); return; }
    this.market.latestSales(cid).subscribe({
      next: (s) => this.sales.set(s),
      error: () => this.error.set('Could not load market sales.'),
    });
  }
  logout(): void { this.router.navigate(['/login']); }
}
