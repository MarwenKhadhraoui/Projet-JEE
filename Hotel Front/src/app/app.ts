import { Component, computed, effect, HostListener, inject, signal, untracked } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Hotel } from './core/store';
import { groups, ICONS, ROLES, TITLES } from './core/models';
import { initials } from './core/format';
import { Brand, Icon } from './shared/icons';
import { Modal } from './shared/modal';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Icon, Brand, Modal],
  templateUrl: './app.html',
})
export class App {
  h = inject(Hotel);
  api = this.h.api;
  roles = ROLES;
  icons = ICONS;
  titles = TITLES;
  initials = initials;
  menu = signal(false);
  profile = signal(false);
  nav = computed(() =>
    groups
      .map((g) => ({ ...g, keys: g.keys.filter((k) => this.api.pages().includes(k)) }))
      .filter((g) => g.keys.length),
  );
  pending = computed(() => this.h.tables().reservations.filter((b) => b.statut === 'EN_ATTENTE').length);
  constructor() {
    effect(() => {
      this.api.session();
      const signedIn = !!this.api.user();
      untracked(() => {
        this.dismiss();
        this.h.reset();
        if (signedIn) void this.h.refresh();
      });
    });
  }
  dismiss() {
    this.menu.set(false);
    this.profile.set(false);
  }
  @HostListener('window:keydown', ['$event'])
  shortcut(e: KeyboardEvent) {
    if (e.key === 'Escape') this.dismiss();
    if (this.api.user() && (e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
      e.preventDefault();
      if (!this.h.modal()) this.h.open('chercher');
    }
  }
}
