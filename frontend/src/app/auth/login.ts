import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { AuthSession } from './auth-session';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, InputTextModule, ButtonModule],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login {
  private readonly session = inject(AuthSession);
  private readonly router = inject(Router);
  private readonly usernameInput = viewChild.required<ElementRef<HTMLInputElement>>('usernameInput');
  private readonly passwordInput = viewChild.required<ElementRef<HTMLInputElement>>('passwordInput');

  protected readonly form = inject(FormBuilder).nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly showPassword = signal(false);

  protected togglePassword(): void {
    this.showPassword.update((visible) => !visible);
  }

  protected async submit(): Promise<void> {
    if (this.busy()) {
      return;
    }
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      const field = this.form.controls.username.invalid ? this.usernameInput : this.passwordInput;
      field().nativeElement.focus();
      return;
    }

    this.busy.set(true);
    try {
      const { username, password } = this.form.getRawValue();
      await this.session.signIn(username, password);
      this.form.controls.password.reset();
      await this.router.navigate(['/']);
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        this.error.set('Identifiant ou mot de passe incorrect.');
      } else if (error instanceof HttpErrorResponse && error.status === 429) {
        this.error.set('Trop de tentatives. Réessayez dans quelques instants.');
      } else {
        this.error.set('La connexion a échoué. Réessayez.');
      }
    } finally {
      this.busy.set(false);
    }
  }
}
