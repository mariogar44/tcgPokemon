export interface Portfolio { id: number; name: string; createdAt: string; }
export interface AuthResponse { token: string; userId: number; email: string; }
export interface Credentials { email: string; password: string; }
export interface MarketSale { cardId: string; price: number; currency: string; source: string; soldAt?: string; }
export interface CatalogCard { id: string; name: string; set: string; number: string; rarity: string; imageUrl: string; marketPrice: number; trend: number; }
