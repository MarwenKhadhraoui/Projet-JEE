import {
  AfterViewInit,
  Component,
  computed,
  ElementRef,
  inject,
  input,
  signal,
  viewChild,
} from '@angular/core';
import { Router } from '@angular/router';
import { Hotel, DialogData } from '../core/store';
import { message } from '../core/api';
import { date, guest, label, money, normalize, titleOf, today } from '../core/format';
import { Kind, Role, ROLES, Row, SINGULAR, TITLES, ICONS, Page, Invoice } from '../core/models';
import { details, cells } from './fields';
import { Icon } from './icons';
import { Editor } from './editor';
const ACTIONS: Record<string, string> = {
  confirmer: 'Confirmer la réservation',
  refuser: 'Refuser la réservation',
  annuler: 'Annuler la réservation',
  'check-in': 'Enregistrer l’arrivée',
  'check-out': 'Enregistrer le départ',
  payer: 'Marquer comme payée',
  supprimer: 'Supprimer',
  activer: 'Activer',
  desactiver: 'Désactiver',
  dissocier: 'Dissocier le compte',
};
@Component({ selector: 'app-modal', imports: [Icon, Editor], templateUrl: './modal.html' })
export class Modal implements AfterViewInit {
  h = inject(Hotel);
  router = inject(Router);
  data = input.required<DialogData>();
  private dialog = viewChild.required<ElementRef<HTMLDialogElement>>('box');
  actions = ACTIONS;
  singular = SINGULAR;
  titles = TITLES;
  icons = ICONS;
  roles = Object.keys(ROLES) as Role[];
  label = label;
  titleOf = titleOf;
  date = date;
  today = today();
  guest = guest;
  money = money;
  details = details;
  busy = signal(false);
  error = signal('');
  verified = signal<boolean | null>(null);
  search = signal('');
  get k() {
    return this.data().kind!;
  }
  get r() {
    return this.data().row!;
  }
  get action() {
    return this.data().action!;
  }
  get b() {
    return this.k === 'reservations' && this.r && 'dateArrivee' in this.r ? this.r : null;
  }
  get stay() {
    return this.k === 'sejours' && this.r && 'dateArriveePrevue' in this.r ? this.r : null;
  }
  get bill() {
    return this.k === 'factures' && this.r && 'lignes' in this.r ? this.r : null;
  }
  get client() {
    return this.k === 'clients' && this.r && 'cin' in this.r ? this.r : null;
  }
  get active() {
    return this.r && 'actif' in this.r ? this.r.actif : null;
  }
  get destructive() {
    return ['annuler', 'supprimer', 'refuser', 'dissocier', 'desactiver'].includes(this.action);
  }
  relatedStay = computed(() =>
    this.b ? this.h.tables().sejours.find((s) => s.reservationId === this.b!.id) : undefined,
  );
  relatedBill = computed(() =>
    this.stay ? this.h.tables().factures.find((f) => f.sejourId === this.stay!.id) : undefined,
  );
  charges = computed(() => this.h.tables().consommations.filter((c) => c.sejourId === this.stay?.id));
  pending = computed(() => this.h.tables().reservations.filter((b) => b.statut === 'EN_ATTENTE'));
  results = computed(() => {
    const term = normalize(this.search());
    const pages = this.h.api.pages().filter((k) => normalize(TITLES[k]).includes(term));
    const records: { k: Kind; r: Row }[] = [];
    if (term)
      for (const k of Object.keys(this.h.tables()) as Kind[]) {
        if (!this.h.api.pages().includes(k)) continue;
        const found = this.h
          .tables()
          [k].filter((r) => normalize(cells(r).join(' ') + ' #' + r.id).includes(term))
          .slice(0, 5);
        for (const r of found) records.push({ k, r });
      }
    return { pages, records };
  });
  heading = computed(() => {
    switch (this.data().mode) {
      case 'voir':
        return SINGULAR[this.k] + ' n° ' + this.r.id;
      case 'creer':
        return (
          (['clients', 'services', 'paquets', 'utilisateurs'].includes(this.k)
            ? 'Ajouter un '
            : 'Ajouter une ') + SINGULAR[this.k].toLowerCase()
        );
      case 'modifier':
        return (
          'Modifier ' +
          {
            clients: 'le client',
            categories: 'la catégorie',
            chambres: 'la chambre',
            utilisateurs: 'l’utilisateur',
            consommations: 'la quantité',
            reservations: 'la réservation',
            services: 'le service',
            paquets: 'le paquet',
            factures: 'la facture',
            sejours: 'le séjour',
          }[this.k]
        );
      case 'associer':
        return 'Associer un compte';
      case 'motdepasse':
        return 'Modifier le mot de passe';
      case 'action':
        return ACTIONS[this.action];
      case 'chercher':
        return 'Rechercher';
      case 'alertes':
        return 'Réservations en attente';
      case 'roles':
        return 'Changer de rôle';
    }
  });
  ngAfterViewInit() {
    const dialog = this.dialog().nativeElement;
    dialog.showModal();
    dialog.querySelector<HTMLInputElement>('input[type=search]')?.focus();
  }
  onBackdrop(event: MouseEvent) {
    if (event.target === this.dialog().nativeElement) this.close();
  }
  close() {
    if (!this.busy()) this.h.modal.set(null);
  }
  navigate(page: Page) {
    this.close();
    void this.router.navigateByUrl('/' + page);
  }
  print() {
    window.print();
  }
  async verify() {
    this.busy.set(true);
    this.error.set('');
    try {
      this.verified.set(await this.h.api.get<boolean>('/factures/' + this.r.id + '/verifier'));
    } catch (e) {
      this.error.set(message(e));
    } finally {
      this.busy.set(false);
    }
  }
  async execute() {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set('');
    const session = this.h.api.session();
    const a = this.action,
      id = this.r.id,
      remove = a === 'supprimer';
    const path = '/' + (a === 'check-in' ? 'sejours' : this.k) + '/' + id + (remove ? '' : '/' + a);
    try {
      const res = await this.h.api.request<Row>(
        remove ? 'DELETE' : a === 'check-in' ? 'POST' : 'PATCH',
        path,
      );
      if (this.h.api.session() !== session) return;
      await this.h.refreshAfter(a === 'check-in' ? 'sejours' : this.k);
      if (this.h.api.session() !== session) return;
      if (a === 'check-out') this.h.open('voir', 'factures', res as Invoice);
      else if (a === 'check-in') this.h.open('voir', 'sejours', res);
      else this.h.modal.set(null);
      this.h.notify(
        a === 'check-out'
          ? 'Départ enregistré. Facture générée.'
          : a === 'payer'
            ? 'Paiement enregistré.'
            : 'Opération effectuée.',
      );
    } catch (e) {
      this.error.set(message(e));
    } finally {
      this.busy.set(false);
    }
  }
}
