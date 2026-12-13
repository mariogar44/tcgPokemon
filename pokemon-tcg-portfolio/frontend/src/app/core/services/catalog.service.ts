import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CatalogCard } from '../models/models';
@Injectable({ providedIn: 'root' })
export class CatalogService {
  constructor(private readonly http: HttpClient) {}
  search(query: string): Observable<CatalogCard[]> { return this.http.get<CatalogCard[]>(`${environment.apiUrl}/catalog/search?q=${encodeURIComponent(query)}`); }
}
