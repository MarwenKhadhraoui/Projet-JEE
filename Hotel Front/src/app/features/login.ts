import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, message, preview } from '../core/api';
import { Icon, Brand } from '../shared/icons';
@Component({
  selector: 'app-login',
  imports: [FormsModule, Icon, Brand],
  template: ` <main class="login">
    <section class="poster">
      <app-brand />
      <div class="signature">Côte méditerranéenne &nbsp; · &nbsp; Tunisie</div>
    </section>
    <section class="sign-in">
      <div>
        <app-brand />
        @if (!preview) {
          <div class="eyebrow">Espace hôtelier</div>
          <h1>Bienvenue</h1>
          <p>Connectez-vous à votre espace GLSI Hotel.</p>
          <form (ngSubmit)="submit()" ngNativeValidate>
            <label
              >Adresse e-mail
              <div class="field-icon">
                <ui-icon name="Mail" /><input
                  type="email"
                  name="email"
                  autocomplete="username"
                  required
                  maxlength="100"
                  placeholder="nom@exemple.com"
                  [(ngModel)]="email"
                />
              </div>
            </label>
            <label
              >Mot de passe
              <div class="field-icon">
                <ui-icon name="LockKeyhole" /><input
                  [type]="visible() ? 'text' : 'password'"
                  name="password"
                  autocomplete="current-password"
                  placeholder="Votre mot de passe"
                  required
                  [(ngModel)]="password"
                />
                <button
                  type="button"
                  class="icon-btn"
                  (click)="visible.set(!visible())"
                  [attr.aria-label]="visible() ? 'Masquer le mot de passe' : 'Afficher le mot de passe'"
                >
                  <ui-icon [name]="visible() ? 'EyeOff' : 'Eye'" />
                </button>
              </div>
            </label>
            @if (error() || api.notice()) {
              <div class="notice" role="alert">{{ error() || api.notice() }}</div>
            }
            <button class="btn primary" [disabled]="busy()">
              {{ busy() ? 'Connexion…' : 'Se connecter' }}<ui-icon name="ArrowRight" />
            </button>
          </form>
          <div class="or">ou</div>
        } @else {
          <div class="eyebrow">Aperçu hors ligne</div>
          <h1>Hôtel Rivage</h1>
          <p>Explorez l’application avec des données fictives.</p>
        }
        <button class="btn secondary" [disabled]="busy()" (click)="api.explore()">
          <ui-icon name="Monitor" />Explorer la démo
        </button>
        <small>Données fictives · Aucune connexion nécessaire</small>
      </div>
    </section>
  </main>`,
})
export class LoginPage {
  api = inject(Api);
  preview = preview;
  email = '';
  password = '';
  visible = signal(false);
  busy = signal(false);
  error = signal('');
  async submit() {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set('');
    try {
      await this.api.login(this.email, this.password);
    } catch (e) {
      this.error.set(message(e));
    } finally {
      this.busy.set(false);
    }
  }
}
