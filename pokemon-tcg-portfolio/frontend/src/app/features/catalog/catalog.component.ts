import { CommonModule } from '@angular/common';
import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CatalogCard } from '../../core/models/models';
import { CatalogService } from '../../core/services/catalog.service';
@Component({ standalone: true, imports: [FormsModule, CommonModule, RouterLink], selector: 'app-catalog', template: `<div class="catalog-page"><header class="topbar"><div class="logo"><span>✦</span> pokéfolio</div><nav><a routerLink="/portfolio">Overview</a><a routerLink="/market">Market</a><a class="active">Catalog</a></nav><button class="ghost" (click)="logout()">Sign out</button></header><main class="content"><section class="section-heading catalog-heading"><div><p class="eyebrow">CATALOG SEARCH</p><h2>Trading card catalog</h2></div><input class="search" [(ngModel)]="query" (ngModelChange)="search($event)" placeholder="Search cards by name, set or number…"></section><section class="cards-row"><article class="tcg-card" *ngFor="let card of cards()"><img [src]="card.imageUrl" [alt]="card.name"><div><h3>{{card.name}}</h3><small>{{card.set}} · {{card.number}}</small><strong>{{card.marketPrice | currency}}</strong><span [class.down]="card.trend < 0" class="up">{{card.trend > 0 ? '↑' : '↓'}} {{card.trend | number:'1.1-1'}}%</span></div></article><article class="tcg-card empty" *ngIf="cards().length === 0"><span>No cards found.</span></article></section><p class="error" *ngIf="error()">{{ error() }}</p></main></div>` })
export class CatalogComponent {
  query = '';
  cards = signal<CatalogCard[]>([]);
  error = signal('');
  constructor(private readonly catalog: CatalogService, private readonly router: Router) {}
  search(q: string): void {
    this.catalog.search(q.trim()).subscribe({
      next: (c) => this.cards.set(c),
      error: () => this.error.set('Could not load catalog.'),
    });
  }
  logout(): void { this.router.navigate(['/login']); }
}
