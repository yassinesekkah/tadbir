import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { AuthSession, CurrentActor } from '../auth/auth-session';

@Component({
  selector: 'app-home',
  imports: [ButtonModule],
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class Home {
  private readonly session = inject(AuthSession);
  private readonly router = inject(Router);

  protected readonly actor = this.session.actor;
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly roleLabels: Record<CurrentActor['role'], string> = {
    ADMIN: 'Administration',
    MANAGER: 'Responsable de département',
    FINANCE: 'Finance',
    BUYER: 'Achats',
  };

  protected async signOut(): Promise<void> {
    if (this.busy()) {
      return;
    }

    this.busy.set(true);
    this.error.set('');
    try {
      await this.session.signOut();
      await this.router.navigate(['/login']);
    } catch {
      this.error.set('La déconnexion a échoué. Réessayez.');
    } finally {
      this.busy.set(false);
    }
  }
}
