import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private baseUrl = 'http://localhost:8080/api/auth';

  constructor(private http: HttpClient) {}

  login(username: string, password: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/login`, { username, password });
  }

  register(username: string, password: string, email: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/register`, {
      username,
      password,
      email
    });
  }


  saveToken(token: string, tokenType: string) {
    localStorage.setItem('token', token);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    localStorage.removeItem('userId');
  }

  // New helpers
  saveUsername(username: string) {
    localStorage.setItem('username', username);
  }

  getUsername(): string | null {
    return localStorage.getItem('username');
  }

  saveUserId(id: number) {
    localStorage.setItem('userId', String(id));
  }

  getUserId(): number | null {
    const id = localStorage.getItem('userId');
    return id ? Number(id) : null;
  }

  // New: decode JWT payload (basic, no verification) and get subject
  decodeToken(token?: string): any | null {
    const t = token ?? this.getToken();
    if (!t) return null;
    try {
      const parts = t.split('.');
      if (parts.length !== 3) return null;
      const payload = parts[1];
      // atob for base64, but token uses base64url, so replace chars
      const json = decodeURIComponent(atob(payload.replace(/-/g, '+').replace(/_/g, '/')).split('').map(function(c) {
        return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
      }).join(''));
      return JSON.parse(json);
    } catch (e) {
      return null;
    }
  }

  getUsernameFromToken(): string | null {
    const payload = this.decodeToken();
    return payload?.sub ?? payload?.username ?? null;
  }

  // Get roles from JWT token
  getRolesFromToken(): string[] {
    const payload = this.decodeToken();
    if (!payload) return [];

    // JWT token stores authorities as array, usually in 'authorities' field or similar
    const authorities = payload.authorities || payload.roles || [];
    return Array.isArray(authorities)
      ? authorities.map((auth: any) => typeof auth === 'string' ? auth : auth.authority || '')
      : [];
  }

  // Check if user has a specific role
  hasRole(role: string): boolean {
    const roles = this.getRolesFromToken();
    return roles.some(r => r.includes(role));
  }

  // Check if user is admin
  isAdmin(): boolean {
    return this.hasRole('ADMIN');
  }
}
