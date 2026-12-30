import { HttpBackend, HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';

interface AccessGrant {
  accessToken: string;
  expiresAt: string;
}

type Role = 'ADMIN' | 'MANAGER' | 'FINANCE' | 'BUYER';

export interface CurrentActor {
  id: string;
  username: string;
  fullName: string;
  role: Role;
  departmentId: string;
}

@Injectable({ providedIn: 'root' })
export class AuthSession {
  // Authentication requests bypass the bearer interceptor, including the current-actor
  // lookup that confirms a newly issued grant before exposing the workspace.
  private readonly http = new HttpClient(inject(HttpBackend));
  private readonly currentActor = signal<CurrentActor | null>(null);
  readonly actor = this.currentActor.asReadonly();

  private grant: AccessGrant | null = null;
  private refreshInFlight: Promise<string | null> | null = null;
  private canRefresh = true;
  private signingOut = false;

  async signIn(username: string, password: string): Promise<void> {
    const grant = await this.authPost<AccessGrant>('/api/auth/login', { username, password });
    await this.acceptGrant(grant);
  }

  accessToken(): Promise<string | null> {
    if (this.signingOut) {
      return Promise.resolve(null);
    }
    if (this.grant && Date.parse(this.grant.expiresAt) > Date.now()) {
      return Promise.resolve(this.grant.accessToken);
    }
    if (!this.canRefresh) {
      return Promise.resolve(null);
    }
    if (!this.refreshInFlight) {
      this.refreshInFlight = this.refresh().finally(() => {
        this.refreshInFlight = null;
      });
    }
    return this.refreshInFlight;
  }

  async signOut(): Promise<void> {
    this.signingOut = true;
    try {
      // Let a refresh already sent by this tab finish so logout uses its new cookie.
      await this.refreshInFlight?.catch(() => undefined);
      await this.authPost<void>('/api/auth/session/logout');
      this.clearSession();
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        this.clearSession();
      } else {
        throw error;
      }
    } finally {
      this.signingOut = false;
    }
  }

  invalidateIfCurrent(token: string): boolean {
    if (this.grant?.accessToken !== token) {
      return false;
    }
    this.clearSession();
    return true;
  }

  private async refresh(): Promise<string | null> {
    try {
      const grant = await this.authPost<AccessGrant>('/api/auth/session/refresh');
      await this.acceptGrant(grant);
      return grant.accessToken;
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        this.clearSession();
        return null;
      }
      throw error;
    }
  }

  private async acceptGrant(grant: AccessGrant): Promise<void> {
    const actor = await firstValueFrom(
      this.http.get<CurrentActor>('/api/current-actor', {
        headers: { Authorization: `Bearer ${grant.accessToken}` },
      }),
    );
    this.grant = grant;
    this.currentActor.set(actor);
    this.canRefresh = true;
  }

  private async authPost<T>(url: string, body: object = {}): Promise<T> {
    const csrf = await firstValueFrom(this.http.get<{ token: string }>('/api/auth/csrf'));
    return firstValueFrom(this.http.post<T>(url, body, {
      headers: { 'X-XSRF-TOKEN': csrf.token },
    }));
  }

  private clearSession(): void {
    this.grant = null;
    this.currentActor.set(null);
    this.canRefresh = false;
  }
}
