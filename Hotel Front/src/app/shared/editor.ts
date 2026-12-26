import { Component, inject, input, OnInit, OnDestroy, signal, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DialogData, Hotel } from '../core/store';
import { message, Method, Params } from '../core/api';
import { currency, guest, label, localDate, money, nights, ROOM_STATE, titleOf, today } from '../core/format';
import { ROLES, Room, Row, User } from '../core/models';
import { Icon } from './icons';

type Value = string | number | null;
interface Choice {
  id: Value;
  text: string;
}
interface Field {
  key: string;
  name: string;
  type?: string;
  full?: boolean;
  optional?: boolean;
  choices?: Choice[];
  min?: number | string;
  max?: number;
  step?: number;
  pattern?: string;
  disabled?: boolean;
}
const choice = (id: Value, text: string): Choice => ({ id, text });
const select = (key: string, name: string, choices: Choice[], full = true): Field => ({
  key,
  name,
  type: 'select',
  full,
  choices,
});
const count = (key: string, name: string, min = 1): Field => ({ key, name, type: 'number', min, step: 1 });
const price = (key = 'prix', name = 'Prix'): Field => ({
  key,
  name: name + ' (' + currency + ')',
  type: 'number',
  min: 0.001,
  max: 999999999.999,
  step: 0.001,
});
const password = (key: string, name: string): Field => ({ key, name, type: 'password', full: true, max: 72 });
const names: Field[] = [
  { key: 'prenom', name: 'Prénom', max: 50 },
  { key: 'nom', name: 'Nom', max: 50 },
];
const itemName: Field = { key: 'nom', name: 'Nom', full: true, max: 100 };
const description: Field = {
  key: 'description',
  name: 'Description',
  type: 'textarea',
  full: true,
  max: 500,
  optional: true,
};
const positive = (n: number) => Number.isInteger(n) && n > 0;

@Component({ selector: 'app-editor', imports: [FormsModule, Icon], templateUrl: './editor.html' })
export class Editor implements OnInit, OnDestroy {
  h = inject(Hotel);
  data = input.required<DialogData>();
  close = output<void>();
  pending = output<boolean>();
  fields: Field[] = [];
  values: Record<string, Value> = {};
  lines: { serviceId: number | null; quantite: number }[] = [];
  saving = signal(false);
  checking = signal(false);
  error = signal('');
  rooms = signal<Room[]>([]);
  private check = 0;
  readonly t = this.h.tables();
  readonly activeServices = this.t.services.filter((s) => s.actif);
  readonly money = money;
  get booking() {
    return this.data().kind === 'reservations';
  }
  get bundle() {
    return this.data().kind === 'paquets';
  }
  get room() {
    return this.rooms().find((c) => c.id === this.values['chambreId']);
  }
  get duration() {
    return nights(String(this.values['dateArrivee']), String(this.values['dateDepart']));
  }
  get nightly() {
    const r = this.data().row;
    return r && 'dateArrivee' in r && r.chambreId === this.room?.id ? r.prixNuit : this.room?.prixNuit || 0;
  }
  ngOnInit() {
    const d = this.data(),
      r = d.row,
      t = this.t;
    const editing = d.mode === 'modifier';
    if (d.mode === 'motdepasse') {
      this.fields = [
        password('ancienMotDePasse', 'Mot de passe actuel'),
        password('nouveauMotDePasse', 'Nouveau mot de passe'),
        password('confirmationMotDePasse', 'Confirmer le mot de passe'),
      ];
    } else if (d.mode === 'associer') {
      const choices = t.utilisateurs
        .filter((u) => u.role === 'CLIENT' && u.actif && !t.clients.some((c) => c.utilisateurId === u.id))
        .map((u) => choice(u.id, titleOf(u) + ' · ' + u.email));
      this.fields = [select('utilisateurId', 'Compte client disponible', choices)];
    } else
      switch (d.kind) {
        case 'clients':
          this.fields = [
            ...names.map((f) => ({
              ...f,
              disabled: !!(this.h.desk() && r && 'utilisateurId' in r && r.utilisateurId),
            })),
            { key: 'cin', name: 'CIN', max: 20 },
            { key: 'telephone', name: 'Téléphone', type: 'tel', max: 16, pattern: '[+]?[0-9]{8,15}' },
            { key: 'adresse', name: 'Adresse', max: 255, full: true, optional: true },
          ];
          break;
        case 'utilisateurs':
          this.fields = [
            ...names,
            { key: 'email', name: 'Adresse e-mail', type: 'email', full: true, max: 100 },
            select(
              'role',
              'Rôle',
              Object.entries(ROLES).map(([k, v]) => choice(k, v)),
            ),
          ];
          if (!editing) this.fields.push(password('motDePasse', 'Mot de passe initial'));
          break;
        case 'chambres':
          this.fields = [
            { key: 'numero', name: 'Numéro', max: 10 },
            count('etage', 'Étage', 0),
            select(
              'categorieId',
              'Catégorie',
              t.categories.map((c) => choice(c.id, c.nom + ' · ' + money(c.prixNuit))),
            ),
            select(
              'etat',
              'État',
              ROOM_STATE.map((s) => choice(s, label(s))),
            ),
          ];
          break;
        case 'categories':
          this.fields = [
            itemName,
            count('capacite', 'Capacité'),
            price('prixNuit', 'Prix par nuit'),
            description,
          ];
          break;
        case 'services':
        case 'paquets':
          this.fields = [itemName, { ...price(), full: true }, description];
          if (this.bundle)
            this.lines =
              r && 'services' in r
                ? r.services.map((s) => ({ serviceId: s.serviceId, quantite: s.quantite }))
                : [{ serviceId: null, quantite: 1 }];
          break;
        case 'reservations':
          this.fields = [
            select(
              'clientId',
              'Client',
              t.clients.map((c) => choice(c.id, titleOf(c) + ' · ' + c.cin)),
            ),
            { key: 'dateArrivee', name: 'Arrivée', type: 'date', min: today() },
            { key: 'dateDepart', name: 'Départ', type: 'date', min: today(1) },
            { ...count('nombrePersonnes', 'Nombre de personnes'), full: true },
          ];
          break;
        case 'consommations': {
          if (!editing) {
            if (!this.h.guest())
              this.fields.push(
                select(
                  'sejourId',
                  'Séjour en cours',
                  t.sejours
                    .filter((s) => s.statut === 'EN_COURS')
                    .map((s) =>
                      choice(s.id, '#' + s.id + ' · ' + guest(s) + ' · Chambre ' + s.chambreNumero),
                    ),
                ),
              );
            this.fields.push(
              select('offre', 'Prestation', [
                ...this.activeServices.map((s) => choice('s' + s.id, s.nom + ' · ' + money(s.prix))),
                ...t.paquets
                  .filter((p) => p.disponible)
                  .map((p) => choice('p' + p.id, 'Paquet · ' + p.nom + ' · ' + money(p.prix))),
              ]),
            );
          }
          this.fields.push({ ...count('quantite', 'Quantité'), full: true });
          break;
        }
      }
    const defaults: Record<string, unknown> = {
      dateArrivee: today(),
      dateDepart: today(1),
      nombrePersonnes: 1,
      etage: 0,
      etat: 'EN_SERVICE',
      capacite: 2,
      quantite: 1,
      ...r,
      ...d.initial,
    };
    if (d.mode === 'associer') defaults['utilisateurId'] = null;
    for (const f of this.fields)
      this.values[f.key] = (defaults[f.key] as Value) ?? (f.type === 'select' ? null : '');
    if (this.booking) {
      this.values['chambreId'] = (defaults['chambreId'] as number) ?? null;
      void this.checkRooms();
    }
  }
  changed(key: string) {
    if (!this.booking) return;
    if (
      key === 'dateArrivee' &&
      this.values[key] &&
      String(this.values[key]) >= String(this.values['dateDepart'])
    ) {
      this.values['dateDepart'] = today(1, localDate(String(this.values[key])));
    }
    if (['dateArrivee', 'dateDepart', 'nombrePersonnes'].includes(key)) void this.checkRooms();
  }
  async checkRooms() {
    const key = ++this.check;
    const dateArrivee = String(this.values['dateArrivee']),
      dateDepart = String(this.values['dateDepart']);
    const nombrePersonnes = Number(this.values['nombrePersonnes']);
    this.checking.set(false);
    this.rooms.set([]);
    this.error.set('');
    if (dateArrivee < today() || !positive(nombrePersonnes) || !dateDepart || dateDepart <= dateArrivee) {
      this.error.set('Vérifiez les dates et le nombre de personnes. Le départ doit suivre l’arrivée.');
      return;
    }
    this.checking.set(true);
    try {
      const rooms = await this.h.api.get<Room[]>('/chambres/disponibles', {
        dateArrivee,
        dateDepart,
        nombrePersonnes,
      });
      if (key !== this.check) return;
      const r = this.data().row;
      // Le point de terminaison des disponibilités ne connaît pas la réservation en cours de modification.
      if (r && 'dateArrivee' in r && r.statut === 'CONFIRMEE') {
        const room = this.t.chambres.find((c) => c.id === r.chambreId);
        const conflict = this.t.reservations.some(
          (b) =>
            b.id !== r.id &&
            b.chambreId === r.chambreId &&
            ['EN_COURS', 'CONFIRMEE'].includes(b.statut) &&
            b.dateArrivee < dateDepart &&
            b.dateDepart > dateArrivee,
        );
        if (
          room &&
          room.etat === 'EN_SERVICE' &&
          room.capacite >= nombrePersonnes &&
          !conflict &&
          !rooms.some((c) => c.id === room.id)
        )
          rooms.unshift(room);
      }
      if (!rooms.some((c) => c.id === this.values['chambreId'])) this.values['chambreId'] = null;
      this.rooms.set(rooms);
    } catch (e) {
      if (key === this.check) this.error.set(message(e));
    } finally {
      if (key === this.check) this.checking.set(false);
    }
  }
  ngOnDestroy() {
    this.check++;
  }
  async save() {
    if (this.saving() || this.checking()) return;
    const d = this.data(),
      k = d.kind,
      r = d.row;
    const v = { ...this.values };
    for (const f of this.fields) {
      const value = v[f.key];
      if (typeof value === 'string' && f.type !== 'password') v[f.key] = value.trim();
      if (!f.optional && (v[f.key] == null || v[f.key] === '')) {
        this.error.set('Renseignez le champ « ' + f.name + ' ».');
        return;
      }
    }
    if (this.booking && (!this.room || !positive(this.duration))) {
      this.error.set('Choisissez une chambre disponible et des dates valides.');
      return;
    }
    const pass = v['motDePasse'] || v['nouveauMotDePasse'];
    if (pass && (String(pass).length < 8 || new TextEncoder().encode(String(pass)).length > 72)) {
      this.error.set('Le mot de passe doit contenir au moins 8 caractères et au plus 72 octets.');
      return;
    }
    let path = '/' + k + (r ? '/' + r.id : ''),
      method: Method = r ? 'PUT' : 'POST',
      params: Params = {},
      body: unknown = v;
    if (d.mode === 'motdepasse') {
      if (v['nouveauMotDePasse'] !== v['confirmationMotDePasse']) {
        this.error.set('Les deux mots de passe ne correspondent pas.');
        return;
      }
      path = '/auth/change-password';
      method = 'PATCH';
    } else if (d.mode === 'associer') {
      path += '/associer/' + v['utilisateurId'];
      method = 'PATCH';
      body = null;
    } else if (k === 'consommations') {
      if (r) {
        method = 'PATCH';
        path += '/quantite';
        body = null;
        params = { quantite: Number(v['quantite']) };
      } else {
        const offre = String(v['offre']);
        path = '/sejours/' + (this.h.guest() ? this.h.stayId() : v['sejourId']) + '/consommations';
        body = {
          consommations: [
            {
              [offre.startsWith('s') ? 'serviceId' : 'paquetId']: Number(offre.slice(1)),
              quantite: v['quantite'],
            },
          ],
        };
      }
    } else if (k === 'paquets') {
      if (
        !this.lines.length ||
        this.lines.some((l) => !l.serviceId || !positive(l.quantite)) ||
        new Set(this.lines.map((l) => l.serviceId)).size !== this.lines.length
      ) {
        this.error.set('Choisissez au moins un service et utilisez chaque service une seule fois.');
        return;
      }
      body = { ...v, services: this.lines };
    }
    this.saving.set(true);
    this.pending.emit(true);
    this.error.set('');
    const session = this.h.api.session();
    try {
      const saved = await this.h.api.request<Row>(method, path, body, params);
      if (this.h.api.session() !== session) return;
      if (
        d.mode === 'motdepasse' ||
        (k === 'utilisateurs' &&
          saved.id === this.h.api.user()?.id &&
          (saved as User).email !== this.h.api.user()?.email)
      ) {
        this.h.api.logout();
        this.h.api.notice.set('Modification enregistrée. Reconnectez-vous.');
        return;
      }
      if (k) await this.h.refreshAfter(k);
      if (session !== this.h.api.session()) return;
      this.h.notify(
        k === 'reservations' && !r
          ? 'Réservation créée, en attente de confirmation.'
          : 'Enregistrement effectué.',
      );
      this.h.modal.set(null);
    } catch (e) {
      this.error.set(message(e));
    } finally {
      this.saving.set(false);
      this.pending.emit(false);
    }
  }
}
