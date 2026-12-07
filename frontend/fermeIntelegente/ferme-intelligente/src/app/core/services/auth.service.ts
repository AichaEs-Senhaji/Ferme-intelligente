import { Injectable, inject, signal, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';

export interface AuthResponse {
  token: string;
  user: {
    email: string;
    role: string;
  };
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  http = inject(HttpClient);
  platformId = inject(PLATFORM_ID);
  apiUrl = 'http://localhost:3000/api/auth';
  tokenKey = 'ferme_jwt_token';

  isAuthenticated = signal<boolean>(this.hasToken());

  private isBrowser(): boolean {
    return isPlatformBrowser(this.platformId);
  }

  login(email: string, password: string) {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, { email, password }).pipe(
      tap((res) => {
        if (this.isBrowser()) {
          localStorage.setItem(this.tokenKey, res.token);
        }
        this.isAuthenticated.set(true);
      })
    );
  }

  register(nom: string, email: string, password: string) {
    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, { nom, email, password }).pipe(
      tap((res) => {
        if (this.isBrowser()) {
          localStorage.setItem(this.tokenKey, res.token);
        }
        this.isAuthenticated.set(true);
      })
    );
  }

  logout() {
    if (this.isBrowser()) {
      localStorage.removeItem(this.tokenKey);
    }
    this.isAuthenticated.set(false);
  }

  getToken(): string | null {
    if (!this.isBrowser()) {
      return null;
    }
    return localStorage.getItem(this.tokenKey);
  }

  hasToken(): boolean {
    return !!this.getToken();
  }
}