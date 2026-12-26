import { computed, inject, Injectable, signal } from '@angular/core';
import { Api, message } from './api';
import { blankTables, Client, Dashboard, Kind, Tables, TITLES, Revenue, Row, Role } from './models';

export type DialogMode =
  'voir' | 'creer' | 'modifier' | 'associer' | 'motdepasse' | 'chercher' | 'alertes' | 'roles' | 'action';
export interface DialogData {
  mode: DialogMode;
  kind?: Kind;
  row?: Row;
  initial?: Record<string, unknown>;
  action?: string;
}
@Injectable({ providedIn: 'root' })
export class Hotel {
  readonly api = inject(Api);
  readonly tables = signal<Tables>(blankTables());
  readonly dashboard = signal<Dashboard | null>(null);
  readonly client = signal<Client | null>(null);
  readonly stayId = signal<number | null>(null);
  readonly modal = signal<DialogData | null>(null);
  readonly loading = signal(false);
  readonly warnings = signal<string[]>([]);
  readonly toast = signal('');
  readonly role = computed(() => this.api.role()!);
  readonly admin = computed(() => this.role() === 'ADMIN');
  readonly desk = computed(() => this.role() === 'RECEPTIONNISTE');
  readonly guest = computed(() => this.role() === 'CLIENT');
  readonly accountant = computed(() => this.role() === 'COMPTABLE');
  private generation = 0;
  private timer?: ReturnType<typeof setTimeout>;
  open(mode: DialogMode, kind?: Kind, row?: Row, initial?: Record<string, unknown>) {
    this.modal.set({ mode, kind, row, initial });
  }
  confirm(action: string, kind: Kind, row: Row) {
    this.modal.set({ mode: 'action', kind, row, action });
  }
  notify(text: string) {
    clearTimeout(this.timer);
    this.toast.set(text);
    this.timer = setTimeout(() => this.toast.set(''), 4200);
  }
  reset() {
    this.generation++;
    this.tables.set(blankTables());
    this.dashboard.set(null);
    this.client.set(null);
    this.modal.set(null);
    this.warnings.set([]);
    this.toast.set('');
    this.loading.set(false);
    this.stayId.set(null);
  }
  canAdd(k: Kind) {
    return this.admin()
      ? ['categories', 'chambres', 'services', 'paquets', 'clients', 'utilisateurs'].includes(k)
      : this.desk()
        ? ['clients', 'reservations', 'consommations'].includes(k)
        : this.guest() && k === 'consommations' && !!this.stayId();
  }
  canEdit(k: Kind, r: Row) {
    if (k === 'consommations' && 'sejourId' in r)
      return this.desk() && this.tables().sejours.some((s) => s.id === r.sejourId && s.statut === 'EN_COURS');
    if (k === 'reservations')
      return this.desk() && 'statut' in r && ['EN_ATTENTE', 'CONFIRMEE'].includes(r.statut);
    return this.canAdd(k);
  }
  canDelete(k: Kind, r: Row) {
    return this.canEdit(k, r) && !['utilisateurs', 'reservations'].includes(k);
  }
  private async accounting() {
    const annee = new Date().getFullYear();
    const [
      revenusMensuels,
      chiffreAffairesJour,
      chiffreAffairesMois,
      chiffreAffairesAnnee,
      montantEncaisseMois,
      montantImpaye,
    ] = await Promise.all([
      this.api.get<Revenue[]>('/dashboard/revenus-mensuels', { annee }),
      ...[
        'chiffre-affaires/jour',
        'chiffre-affaires/mois',
        'chiffre-affaires/annee',
        'montant-encaisse/mois',
        'montant-impaye',
      ].map((key) => this.api.get<number>('/dashboard/' + key)),
    ] as const);
    return {
      revenusMensuels,
      chiffreAffairesJour,
      chiffreAffairesMois,
      chiffreAffairesAnnee,
      montantEncaisseMois,
      montantImpaye,
    } as Dashboard;
  }
  async loadStay(id: number) {
    const gen = this.generation;
    this.stayId.set(null);
    this.tables.update((t) => ({ ...t, consommations: [] }));
    const rows = await this.api.get<Tables['consommations']>('/sejours/' + id + '/consommations');
    if (gen !== this.generation) return;
    this.stayId.set(id);
    this.tables.update((t) => ({ ...t, consommations: rows }));
  }
  async refresh(keys?: Kind[]) {
    const role = this.role();
    if (!role) return;
    const gen = ++this.generation;
    const issues: string[] = [];
    this.loading.set(true);
    const tables = { ...this.tables() };
    let dashboard = this.dashboard(),
      client = this.client();
    const read = async (name: string, work: () => Promise<void>) => {
      try {
        await work();
      } catch (err) {
        issues.push(name + ' · ' + message(err));
      }
    };
    const jobs: Promise<void>[] = [];
    for (const key of Object.keys(tables) as Kind[]) {
      if (!this.api.pages().includes(key) || (keys && !keys.includes(key))) continue;
      if (role === 'CLIENT' && key === 'consommations' && !this.stayId()) continue;
      const path =
        role === 'CLIENT' && key === 'consommations'
          ? '/sejours/' + this.stayId() + '/consommations'
          : '/' + key + ((key === 'services' || key === 'paquets') && role !== 'ADMIN' ? '/disponibles' : '');
      jobs.push(
        read(TITLES[key], async () => {
          const values = await this.api.get<Row[]>(path);
          if (!Array.isArray(values)) throw new Error('Réponse inattendue du serveur.');
          Object.assign(tables, { [key]: values });
        }),
      );
    }
    if (role === 'ADMIN' || role === 'COMPTABLE')
      jobs.push(
        read('Tableau de bord', async () => {
          dashboard =
            role === 'ADMIN' ? await this.api.get<Dashboard>('/dashboard') : await this.accounting();
        }),
      );
    if (role === 'CLIENT' && !keys)
      jobs.push(
        read('Fiche client', async () => {
          client = await this.api.get<Client>('/clients/me');
        }),
      );
    await Promise.all(jobs);
    if (gen !== this.generation) return;
    this.tables.set(tables);
    this.dashboard.set(dashboard);
    this.client.set(client);
    this.warnings.set(issues);
    this.loading.set(false);
  }
  refreshAfter(kind: Kind) {
    const relations: Partial<Record<Kind, Kind[]>> = {
      reservations: ['sejours'],
      sejours: ['reservations', 'factures'],
      consommations: ['sejours'],
      clients: ['reservations', 'utilisateurs', 'sejours'],
      utilisateurs: ['clients'],
      chambres: ['reservations', 'sejours'],
      categories: ['chambres', 'reservations'],
      services: ['paquets'],
    };
    return this.refresh(this.warnings().length ? undefined : [kind, ...(relations[kind] || [])]);
  }
  switchRole(role: Role) {
    this.api.explore(role);
  }
}
