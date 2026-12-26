import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { Login, User, PAGES, Role } from './models';
import { Demo } from '../demo/demo';

declare const RIVAGE_PREVIEW: boolean;
export const preview = RIVAGE_PREVIEW;
export type Method = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';
export type Params = Record<string, string | number>;
const TOKEN_KEY = 'rivage.session';

export function message(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const data = error.error;
    const details = Object.values(data?.validationErrors || {}).join(' ');
    if (details) return details;
    if (error.status === 0 || [502, 503, 504].includes(error.status) || (error.status === 500 && !data))
      return 'Serveur indisponible. Vérifiez que Spring Boot fonctionne sur le port 8080.';
    if (error.status === 401) return 'E-mail ou mot de passe incorrect.';
    if (error.status === 403) return 'Votre compte ne permet pas cette opération.';
    if (error.status >= 500) return 'Le serveur a rencontré une erreur. Réessayez dans un instant.';
    return data?.message || 'La demande a échoué. Vérifiez les informations saisies.';
  }
  return error instanceof Error ? error.message : 'Impossible de terminer cette opération.';
}

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);
  private router = inject(Router);
  private token = '';
  private simulation: Demo | null = null;
  private expiry?: ReturnType<typeof setTimeout>;
  readonly user = signal<User | null>(null);
  readonly demo = signal(false);
  readonly role = computed(() => this.user()?.role);
  readonly pages = computed(() => (this.user() ? PAGES[this.user()!.role] : []));
  readonly notice = signal('');
  readonly session = signal(0);
  private setToken(token: string, expiresAt = 0) {
    clearTimeout(this.expiry);
    this.token = token;
    if (token && expiresAt > 0)
      this.expiry = setTimeout(() => this.logout(true), Math.max(0, expiresAt - Date.now()));
    try {
      if (token) sessionStorage.setItem(TOKEN_KEY, JSON.stringify({ token, expiresAt }));
      else sessionStorage.removeItem(TOKEN_KEY);
    } catch {
      /* Le stockage peut être désactivé par le navigateur. */
    }
  }
  async restore() {
    if (preview) {
      this.explore('ADMIN', false);
      return;
    }
    try {
      const saved = JSON.parse(sessionStorage.getItem(TOKEN_KEY) || 'null');
      if (!saved?.token || typeof saved.token !== 'string') return;
      if (saved.expiresAt > 0 && saved.expiresAt <= Date.now()) {
        this.setToken('');
        this.notice.set('La session a expiré. Veuillez vous reconnecter.');
        return;
      }
      this.setToken(saved.token, saved.expiresAt);
    } catch {
      this.setToken('');
      return;
    }
    try {
      const restored = await this.get<User>('/auth/me');
      if (this.token) this.user.set(restored);
    } catch (err) {
      this.setToken('');
      if (!this.notice()) this.notice.set(message(err));
    }
  }
  async login(email: string, motDePasse: string) {
    if (preview) return;
    const result = await this.request<Login>('POST', '/auth/login', { email: email.trim(), motDePasse });
    if (!result?.token || !PAGES[result.utilisateur?.role]) throw new Error('Réponse de connexion invalide.');
    this.setToken(result.token, result.expiresIn > 0 ? Date.now() + result.expiresIn * 1000 : 0);
    this.notice.set('');
    this.user.set(result.utilisateur);
    this.session.update((i) => i + 1);
    await this.router.navigateByUrl('/' + this.pages()[0], { replaceUrl: true });
  }
  explore(role: Role = 'ADMIN', navigate = true) {
    this.setToken('');
    this.simulation ??= new Demo();
    this.user.set(this.simulation.identity(role));
    this.demo.set(true);
    this.session.update((i) => i + 1);
    this.notice.set('');
    if (navigate) void this.router.navigateByUrl('/' + this.pages()[0], { replaceUrl: true });
  }
  logout(expired = false) {
    this.setToken('');
    this.user.set(null);
    this.session.update((i) => i + 1);
    this.demo.set(false);
    this.simulation = null;
    this.notice.set(expired ? 'La session a expiré. Veuillez vous reconnecter.' : '');
    void this.router.navigateByUrl('/connexion', { replaceUrl: true });
  }
  get<T>(path: string, params: Params = {}) {
    return this.request<T>('GET', path, null, params);
  }
  async request<T>(method: Method, path: string, body: unknown = null, params: Params = {}): Promise<T> {
    if (this.simulation) return this.simulation.handle(method, path, body, params) as T;
    if (preview) throw new Error('L’aperçu est hors ligne.');
    const token = this.token;
    const headers: Record<string, string> = {};
    if (token && path !== '/auth/login') headers['Authorization'] = 'Bearer ' + token;
    try {
      return await firstValueFrom(
        this.http.request<T>(method, '/api' + path, {
          body,
          headers,
          params: new HttpParams({ fromObject: params }),
          timeout: 15000,
        }),
      );
    } catch (err) {
      if (err instanceof HttpErrorResponse && err.status === 401 && token && token === this.token)
        this.logout(true);
      throw err;
    }
  }
}
