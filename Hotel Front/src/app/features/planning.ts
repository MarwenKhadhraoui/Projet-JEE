import { Component, computed, inject, signal } from '@angular/core';
import { Hotel } from '../core/store';
import { date, guest, localDate, nights, today, label, normalize } from '../core/format';
import { Booking, Room } from '../core/models';
import { Icon } from '../shared/icons';

@Component({
  selector: 'app-planning',
  imports: [Icon],
  template: ` <div class="page-head">
      <div>
        <h1>Planning</h1>
        <p>Occupation des chambres sur sept nuits</p>
      </div>
      @if (h.desk()) {
        <button class="btn primary" (click)="h.open('creer', 'reservations')">
          <ui-icon name="Plus" />Nouvelle réservation
        </button>
      }
    </div>
    <section class="panel">
      <div class="tool-row">
        <div class="pager">
          <button class="icon-btn" aria-label="Semaine précédente" (click)="move(-7)">
            <ui-icon name="ChevronLeft" />
          </button>
          <input
            type="date"
            aria-label="Premier jour"
            [value]="start()"
            (change)="start.set($any($event.target).value || today())"
          />
          <button class="icon-btn" aria-label="Semaine suivante" (click)="move(7)">
            <ui-icon name="ChevronRight" />
          </button>
        </div>
        <button class="btn secondary" (click)="start.set(today())">Aujourd’hui</button>
        <div class="spacer"></div>
        <label class="field-icon"
          ><ui-icon name="Search" /><input
            type="search"
            aria-label="Chambre ou catégorie"
            placeholder="Chambre ou catégorie"
            (input)="filter.set($any($event.target).value)"
        /></label>
      </div>
      <div class="plan-key">
        @for (s of ['CONFIRMEE', 'EN_COURS', 'TERMINEE']; track s) {
          <span class="badge {{ s }}">{{ label(s) }}</span>
        }
        <small>Les demandes en attente ne bloquent pas les chambres.</small>
      </div>
      <div class="table-wrap">
        <div class="planner">
          <div class="plan-row plan-first">
            <div>Chambre</div>
            @for (d of days(); track d) {
              <div [class.today]="d === today()">{{ date(d, 'weekday') }} {{ date(d, 'day') }}</div>
            }
          </div>
          @for (r of rows(); track r.c.id) {
            <div class="plan-row">
              <button (click)="h.open('voir', 'chambres', r.c)">
                <b>{{ r.c.numero }}</b
                ><small>{{ r.c.categorieNom }}</small>
              </button>
              @for (d of days(); track d; let j = $index) {
                <button
                  class="plan-cell"
                  [class.today]="d === today()"
                  [style.grid-column]="j + 2"
                  [attr.aria-label]="'Chambre ' + r.c.numero + ' le ' + date(d)"
                  (click)="create(r.c, d)"
                  [disabled]="!h.desk() || d < today() || r.c.etat !== 'EN_SERVICE' || r.covered.has(d)"
                >
                  @if (r.c.etat !== 'EN_SERVICE') {
                    <small>{{ label(r.c.etat) }}</small>
                  }
                </button>
              }
              @for (ev of r.events; track ev.b.id) {
                <button
                  class="stay-bar {{ ev.b.statut }}"
                  [style.grid-column]="ev.start + ' / ' + ev.end"
                  (click)="h.open('voir', 'reservations', ev.b)"
                  [title]="guest(ev.b) + ' · ' + date(ev.b.dateArrivee) + ' → ' + date(ev.b.dateDepart)"
                >
                  {{ guest(ev.b) }}
                </button>
              }
            </div>
          } @empty {
            <div class="empty">Aucune chambre à afficher.</div>
          }
        </div>
      </div>
    </section>`,
})
export class Planning {
  h = inject(Hotel);
  today = today;
  date = date;
  guest = guest;
  label = label;
  start = signal(today());
  filter = signal('');
  days = computed(() => Array.from({ length: 7 }, (_, i) => today(i, localDate(this.start()))));
  rows = computed(() => {
    const t = this.h.tables(),
      days = this.days(),
      from = days[0],
      end = days[6];
    const map = new Map<number, Booking[]>();
    for (const b of t.reservations) {
      if (
        b.dateArrivee > end ||
        b.dateDepart <= from ||
        !['CONFIRMEE', 'EN_COURS', 'TERMINEE'].includes(b.statut)
      )
        continue;
      if (!map.has(b.chambreId)) map.set(b.chambreId, []);
      map.get(b.chambreId)!.push(b);
    }
    return t.chambres
      .filter((c) => normalize(c.numero + ' ' + c.categorieNom).includes(normalize(this.filter())))
      .sort((a, b) => a.numero.localeCompare(b.numero, 'fr', { numeric: true }))
      .map((c) => {
        const covered = new Set<string>();
        const events = (map.get(c.id) || []).map((b) => {
          for (const d of days) if (d >= b.dateArrivee && d < b.dateDepart) covered.add(d);
          return {
            b,
            start: Math.max(0, nights(from, b.dateArrivee)) + 2,
            end: Math.min(7, nights(from, b.dateDepart)) + 2,
          };
        });
        return { c, events, covered };
      });
  });
  move(n: number) {
    this.start.set(today(n, localDate(this.start())));
  }
  create(c: Room, d: string) {
    this.h.open('creer', 'reservations', undefined, {
      chambreId: c.id,
      dateArrivee: d,
      dateDepart: today(1, localDate(d)),
    });
  }
}
