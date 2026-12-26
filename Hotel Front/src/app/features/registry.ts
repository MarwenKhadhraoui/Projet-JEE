import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Kind, TITLES, Row, Room } from '../core/models';
import { Hotel } from '../core/store';
import { BOOKING_STATUS, ROOM_STATE, today, normalize, initials, label } from '../core/format';
import { message } from '../core/api';
import { cells, columns, status } from '../shared/fields';
import { Icon } from '../shared/icons';

@Component({ selector: 'app-registry', imports: [FormsModule, Icon], templateUrl: './registry.html' })
export class RegistryPage {
  h = inject(Hotel);
  key: Kind = inject(ActivatedRoute).snapshot.data['key'];
  heading = TITLES[this.key];
  columns = columns[this.key];
  initials = initials;
  label = label;
  addition: Partial<Record<Kind, string>> = {
    reservations: 'Nouvelle réservation',
    chambres: 'Ajouter une chambre',
    services: 'Nouveau service',
    categories: 'Nouvelle catégorie',
    clients: 'Nouveau client',
    paquets: 'Nouveau paquet',
    utilisateurs: 'Nouvel utilisateur',
    consommations: 'Ajouter une consommation',
  };
  options: Partial<Record<Kind, string[]>> = {
    reservations: BOOKING_STATUS,
    chambres: ROOM_STATE,
    sejours: ['EN_COURS', 'TERMINE'],
    factures: ['PAYEE', 'NON_PAYEE'],
    services: ['ACTIF', 'INACTIF'],
    paquets: ['ACTIF', 'INACTIF'],
    utilisateurs: ['ACTIF', 'INACTIF'],
  };
  query = signal('');
  filter = signal('');
  offset = signal(0);
  size = 12;
  today = today();
  from = this.today;
  to = today(1);
  count = 1;
  stay: number | null = this.h.stayId();
  error = signal('');
  busy = signal(false);
  available = linkedSignal<Room[] | null>(() => {
    this.h.tables();
    return null;
  });
  private records = computed(() => {
    const table: Row[] =
      this.key === 'chambres' && this.available() ? this.available()! : this.h.tables()[this.key];
    const data = table.slice();
    if (this.key === 'chambres')
      data.sort((a, b) =>
        'numero' in a && 'numero' in b ? a.numero.localeCompare(b.numero, 'fr', { numeric: true }) : 0,
      );
    else data.sort((a, b) => b.id - a.id);
    return data.map((row) => ({ row, values: cells(row), status: status(row) }));
  });
  filtered = computed(() => {
    const query = normalize(this.query());
    return this.records().filter(
      (x) =>
        (!this.filter() || this.filter() === x.status) &&
        normalize(x.values.join(' ') + ' #' + x.row.id).includes(query),
    );
  });
  start = computed(() =>
    Math.max(0, Math.min(this.offset(), Math.floor((this.filtered().length - 1) / this.size) * this.size)),
  );
  list = computed(() => this.filtered().slice(this.start(), this.start() + this.size));
  open(row: Row) {
    this.h.open('voir', this.key, row);
  }
  reset() {
    this.offset.set(0);
    this.available.set(null);
    this.error.set('');
    this.filter.set('');
    this.query.set('');
  }
  async lookup() {
    this.busy.set(true);
    this.error.set('');
    try {
      if (this.key === 'chambres') {
        this.available.set(null);
        if (this.from >= this.to || this.from < today())
          throw new Error('Choisissez un départ après l’arrivée et une arrivée à partir d’aujourd’hui.');
        const rooms = await this.h.api.get<Room[]>('/chambres/disponibles', {
          dateArrivee: this.from,
          dateDepart: this.to,
          nombrePersonnes: this.count,
        });
        this.filter.set('');
        this.available.set(rooms);
      } else if (this.stay) await this.h.loadStay(this.stay);
      this.offset.set(0);
    } catch (e) {
      this.error.set(message(e));
    } finally {
      this.busy.set(false);
    }
  }
  reserve(row: Row) {
    this.h.open('creer', 'reservations', undefined, {
      chambreId: row.id,
      dateArrivee: this.from,
      dateDepart: this.to,
      nombrePersonnes: this.count,
    });
  }
}
