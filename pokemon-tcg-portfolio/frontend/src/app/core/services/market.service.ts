import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { MarketSale } from '../models/models';
@Injectable({ providedIn: 'root' })
export class MarketService {
  constructor(private readonly http: HttpClient) {}
  latestSales(cardId: string): Observable<MarketSale[]> { return this.http.get<MarketSale[]>(`${environment.apiUrl}/market/sales/${encodeURIComponent(cardId)}`); }
  price(cardId: string): Observable<MarketSale[]> { return this.latestSales(cardId); }
}
