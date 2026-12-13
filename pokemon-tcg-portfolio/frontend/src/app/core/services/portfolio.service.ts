import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Portfolio } from '../models/models';
@Injectable({ providedIn: 'root' })
export class PortfolioService {
  constructor(private readonly http: HttpClient) {}
  list(): Observable<Portfolio[]> { return this.http.get<Portfolio[]>(`${environment.apiUrl}/portfolios`); }
  create(name: string): Observable<Portfolio> { return this.http.post<Portfolio>(`${environment.apiUrl}/portfolios`, { name }); }
  update(id: number, name: string): Observable<Portfolio> { return this.http.put<Portfolio>(`${environment.apiUrl}/portfolios/${id}`, { name }); }
  remove(id: number): Observable<void> { return this.http.delete<void>(`${environment.apiUrl}/portfolios/${id}`); }
}
