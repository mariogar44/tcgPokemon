import { CommonModule } from '@angular/common';
import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
@Component({ standalone: true, imports: [FormsModule, CommonModule], selector: 'app-register', template: `<main class="auth-shell"><section class="auth-card"><div class="brand-mark">✦</div><p class="eyebrow">POKÉMON TCG · PORTFOLIO</p><h1>Create your account.</h1><p class="subtle">Start tracking your collection today.</p><form (ngSubmit)="submit()"><label>Email<input name="email" type="email" [(ngModel)]="email" required placeholder="you@example.com"></label><label>Password<input name="password" type="password" [(ngModel)]="password" required minlength="8" placeholder="••••••••"></label><button class="primary wide" [disabled]="busy()">{{ busy() ? 'Creating…' : 'Create account' }}</button></form><p class="error" *ngIf="error()">{{ error() }}</p><p class="hint">Already have an account? <a routerLink="/login">Sign in</a></p></section></main>` })
export class RegisterComponent {
  email = '';
  password = '';
  busy = signal(false);
  error = signal('');
  constructor(private readonly auth: AuthService, private readonly router: Router) {}
  submit(): void {
    this.busy.set(true);
    this.error.set('');
    this.auth.register({ email: this.email, password: this.password }).subscribe({
      next: () => this.router.navigate(['/portfolio']),
      error: () => { this.error.set('Unable to create account. Try again.'); this.busy.set(false); },
    });
  }
}
