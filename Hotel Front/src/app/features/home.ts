import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Hotel } from '../core/store';
import { currency, date, guest, initials, label, money, today } from '../core/format';
import { Icon } from '../shared/icons';
import { RevenueChart } from './revenue';
import { Booking } from '../core/models';

@Component({ selector: 'app-home', imports: [Icon, RouterLink, RevenueChart], templateUrl: './home.html' })
export class Home {
  h = inject(Hotel);
  money = money;
  date = date;
  guest = guest;
  initials = initials;
  label = label;
  today = today();
  currency = currency;
  view = signal<'recent' | 'in' | 'out'>('recent');
  bookings = computed(() =>
    this.h
      .tables()
      .reservations.slice()
      .sort((a, b) => b.dateCreation.localeCompare(a.dateCreation) || b.id - a.id),
  );
  arrivals = computed(() =>
    this.bookings().filter((b) => b.statut === 'CONFIRMEE' && b.dateArrivee === this.today),
  );
  departures = computed(() =>
    this.bookings().filter((b) => b.statut === 'EN_COURS' && b.dateDepart === this.today),
  );
  list = computed(() =>
    this.view() === 'recent'
      ? this.bookings().slice(0, 6)
      : this.view() === 'in'
        ? this.arrivals()
        : this.departures(),
  );
  cards = computed(() => {
    const d = this.h.dashboard(),
      t = this.h.tables();
    if (this.h.accountant())
      return [
        {
          text: 'CA du jour',
          value: money(d?.chiffreAffairesJour ?? 0, false),
          icon: 'ChartNoAxesCombined',
          unit: currency,
        },
        {
          text: 'CA du mois',
          value: money(d?.chiffreAffairesMois ?? 0, false),
          icon: 'Wallet',
          unit: currency,
        },
        {
          text: 'Encaissé ce mois',
          value: money(d?.montantEncaisseMois ?? 0, false),
          icon: 'CircleCheck',
          unit: currency,
        },
        { text: 'Impayés', value: money(d?.montantImpaye ?? 0, false), icon: 'ReceiptText', unit: currency },
      ];
    const occupied = d?.chambresOccupees ?? t.sejours.filter((s) => s.statut === 'EN_COURS').length;
    const available = d?.chambresEnService ?? t.chambres.filter((c) => c.etat === 'EN_SERVICE').length;
    return [
      { text: 'Chambres occupées', value: occupied, unit: '/ ' + available, icon: 'BedDouble' },
      {
        text: 'Arrivées du jour',
        value: d?.arriveesDuJour ?? this.arrivals().length,
        icon: 'LogIn',
        unit: '',
      },
      {
        text: 'Départs du jour',
        value: d?.departsDuJour ?? this.departures().length,
        icon: 'LogOut',
        unit: '',
      },
      this.h.desk()
        ? {
            text: 'En attente',
            value: this.bookings().filter((b) => b.statut === 'EN_ATTENTE').length,
            icon: 'CalendarClock',
            unit: '',
          }
        : {
            text: 'CA du mois',
            value: money(d?.chiffreAffairesMois ?? 0, false),
            icon: 'Wallet',
            unit: currency,
          },
    ];
  });
  ring = computed(() => {
    const d = this.h.dashboard();
    if (!d) return [];
    const entries = [
      { title: 'Occupées', n: d.chambresOccupees, color: '#117c71' },
      { title: 'Libres', n: d.chambresLibres, color: '#8ac9c1' },
      { title: 'Maintenance', n: d.chambresEnMaintenance, color: '#edb365' },
      { title: 'Hors service', n: d.chambresHorsService, color: '#c6cfd7' },
    ];
    let offset = 0;
    return entries.map((e) => {
      const len = d.totalChambres ? (e.n / d.totalChambres) * 100 : 0;
      const seg = { ...e, len: Math.max(0, len - Math.min(len / 3, len === 100 ? 0 : 0.72)), offset };
      offset += len;
      return seg;
    });
  });
  percent = computed(() => Math.round(this.h.dashboard()?.tauxOccupation || 0));
  open(b: Booking) {
    const s = this.h.tables().sejours.find((x) => x.reservationId === b.id);
    if (s && this.view() === 'out') this.h.open('voir', 'sejours', s);
    else this.h.open('voir', 'reservations', b);
  }
}
