import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { LoginComponent } from './features/auth/login.component';
import { RegisterComponent } from './features/auth/register/register.component';
import { PortfolioComponent } from './features/portfolio/portfolio.component';
import { MarketComponent } from './features/market/market.component';
import { CatalogComponent } from './features/catalog/catalog.component';
export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'portfolio', component: PortfolioComponent, canActivate: [authGuard] },
  { path: 'market', component: MarketComponent, canActivate: [authGuard] },
  { path: 'catalog', component: CatalogComponent, canActivate: [authGuard] },
  { path: '', pathMatch: 'full', redirectTo: 'portfolio' },
  { path: '**', redirectTo: 'portfolio' },
];
