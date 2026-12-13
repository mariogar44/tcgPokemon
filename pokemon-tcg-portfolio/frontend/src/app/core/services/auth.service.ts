import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse, Credentials } from '../models/models';
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly token = signal<string | null>(null);
  readonly isAuthenticated = () => this.token() !== null;
  constructor(private readonly http: HttpClient) {}
  private persist(response: AuthResponse): AuthResponse { this.token.set(response.token); return response; }
  login(credentials: Credentials): Observable<AuthResponse> { return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/login`, credentials).pipe(tap(response => this.persist(response))); }
  register(credentials: Credentials): Observable<AuthResponse> { return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/register`, credentials).pipe(tap(response => this.persist(response))); }
  logout(): void { this.token.set(null); }
  getToken(): string | null { return this.token(); }
}
