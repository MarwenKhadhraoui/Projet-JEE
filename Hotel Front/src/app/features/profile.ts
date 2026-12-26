import { Component, inject } from '@angular/core';
import { Hotel } from '../core/store';
import { ROLES } from '../core/models';
import { initials } from '../core/format';
import { Icon } from '../shared/icons';
@Component({
  selector: 'app-profile',
  imports: [Icon],
  template: ` <div class="page-head"><h1>Mon profil</h1></div>
    @if (h.api.user(); as u) {
      <section class="panel details profile-panel">
        <span class="avatar big">{{ initials(u.prenom + ' ' + u.nom) }}</span>
        <h2>{{ u.prenom }} {{ u.nom }}</h2>
        <dl>
          <div>
            <dt>Adresse e-mail</dt>
            <dd>{{ u.email }}</dd>
          </div>
          <div>
            <dt>Rôle</dt>
            <dd>{{ roles[u.role] }}</dd>
          </div>
          @if (h.client(); as c) {
            <div>
              <dt>Téléphone</dt>
              <dd>{{ c.telephone }}</dd>
            </div>
            <div>
              <dt>Adresse</dt>
              <dd>{{ c.adresse || '—' }}</dd>
            </div>
          }
        </dl>
        @if (!h.api.demo()) {
          <button class="btn primary" (click)="h.open('motdepasse')">
            <ui-icon name="LockKeyhole" />Modifier le mot de passe
          </button>
        } @else {
          <button class="btn primary" (click)="h.open('roles')">
            <ui-icon name="Monitor" />Changer de rôle
          </button>
        }
      </section>
    }`,
})
export class Profile {
  h = inject(Hotel);
  roles = ROLES;
  initials = initials;
}
