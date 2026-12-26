import { Component, computed, inject, signal } from '@angular/core';
import { Hotel } from '../core/store';
import { currency, money } from '../core/format';
import { Revenue } from '../core/models';
import { message } from '../core/api';
import { Icon } from '../shared/icons';
const monthNames = ['Jan', 'Fév', 'Mar', 'Avr', 'Mai', 'Juin', 'Juil', 'Août', 'Sep', 'Oct', 'Nov', 'Déc'];
@Component({
  selector: 'app-revenue',
  imports: [Icon],
  template: `
    <section class="panel chart-card">
      <div class="panel-head">
        <h2>Chiffre d’affaires</h2>
        <label class="year"
          ><ui-icon name="CalendarDays" [size]="15" />
          <select
            aria-label="Année des revenus"
            [value]="year()"
            (change)="changeYear(+$any($event.target).value)"
          >
            @for (y of years; track y) {
              <option [value]="y">{{ y }}</option>
            }
          </select>
          <ui-icon name="ChevronDown" [size]="15" />
        </label>
      </div>
      <div class="chart-total">
        {{ money(graph().total, false) }} <small>{{ currency }}</small>
      </div>
      @if (error()) {
        <div class="notice">{{ error() }}</div>
      } @else {
        <div class="chart-frame" [class.subdued]="loading()">
          <div class="axis">
            @for (v of graph().ticks; track $index) {
              <span>{{ v }}</span>
            }
          </div>
          <div class="plot" (mouseleave)="active.set(null)">
            @for (v of graph().ticks; track $index) {
              <i class="gridline" [style.top.%]="$index * 25"></i>
            }
            <svg viewBox="0 0 550 160" preserveAspectRatio="none" aria-hidden="true">
              <defs>
                <linearGradient id="tide" x1="0" x2="0" y1="0" y2="1">
                  <stop offset="0%" stop-color="#108d80" stop-opacity=".28" />
                  <stop offset="100%" stop-color="#108d80" stop-opacity=".015" />
                </linearGradient>
              </defs>
              @if (graph().line) {
                <path [attr.d]="graph().area" fill="url(#tide)" />
                <path
                  [attr.d]="graph().line"
                  fill="none"
                  stroke="#0b8077"
                  stroke-linecap="round"
                  stroke-width="2.8"
                  vector-effect="non-scaling-stroke"
                />
              }
            </svg>
            @for (p of graph().points; track p.i) {
              <button
                type="button"
                class="point"
                [class.focused]="active() === p.i"
                [class.current]="p.i === graph().last"
                [style.left.%]="(p.i * 100) / 11"
                (focus)="active.set(p.i)"
                (click)="active.set(p.i)"
                (blur)="active.set(null)"
                (mouseenter)="active.set(p.i)"
                [attr.aria-label]="p.name + ' ' + money(p.amount)"
              >
                @if (p.i <= graph().last) {
                  <span class="mark" [style.top.%]="p.y / 1.6"></span>
                }
                <span class="month">{{ p.name }}</span>
                @if (active() === p.i) {
                  <span
                    class="tip"
                    [class.last]="p.i > 9"
                    [class.first]="p.i < 2"
                    [style.bottom.%]="100 - p.y / 1.6"
                    >{{ money(p.amount) }}</span
                  >
                }
              </button>
            }
          </div>
        </div>
      }
    </section>
  `,
})
export class RevenueChart {
  h = inject(Hotel);
  currency = currency;
  money = money;
  current = new Date().getFullYear();
  years = Array.from({ length: 6 }, (_, i) => this.current - i);
  year = signal(this.current);
  past = signal<Revenue[]>([]);
  active = signal<number | null>(null);
  loading = signal(false);
  error = signal('');
  async changeYear(y: number) {
    this.year.set(y);
    this.active.set(null);
    this.error.set('');
    this.loading.set(false);
    if (y === this.current) return;
    this.loading.set(true);
    this.past.set([]);
    try {
      const result = await this.h.api.get<Revenue[]>('/dashboard/revenus-mensuels', { annee: y });
      if (this.year() === y) this.past.set(result);
    } catch (e) {
      if (this.year() === y) this.error.set(message(e));
    } finally {
      if (this.year() === y) this.loading.set(false);
    }
  }
  graph = computed(() => {
    const rows = this.year() === this.current ? this.h.dashboard()?.revenusMensuels || [] : this.past();
    const last = this.year() === this.current ? new Date().getMonth() : 11;
    const values = monthNames.map((_, i) => Number(rows.find((r) => r.mois === i + 1)?.montant || 0));
    const max = Math.max(...values, 4);
    const unit = 10 ** Math.floor(Math.log10(max / 4));
    const step = Math.ceil(max / 4 / unit) * unit;
    const points = values.map((amount, i) => ({
      i,
      amount,
      x: i * 50,
      y: 160 - (amount / (4 * step)) * 160,
      name: monthNames[i],
    }));
    let line = 'M0 ' + points[0].y;
    for (let i = 1; i <= last; i++) {
      const a = points[i - 1],
        b = points[i];
      const p = points[Math.max(0, i - 2)],
        n = points[Math.min(last, i + 1)];
      const slope1 = (b.y - a.y) * (a.y - p.y) > 0 ? (b.y - p.y) / 6 : 0;
      const slope2 = (n.y - b.y) * (b.y - a.y) > 0 ? (n.y - a.y) / 6 : 0;
      line +=
        ' C' +
        (a.x + 18) +
        ' ' +
        Math.max(0, Math.min(160, a.y + slope1)) +
        ' ' +
        (b.x - 18) +
        ' ' +
        Math.max(0, Math.min(160, b.y - slope2)) +
        ' ' +
        b.x +
        ' ' +
        b.y;
    }
    const ticks = [4, 3, 2, 1, 0].map((i) =>
      (i * step).toLocaleString('fr-FR', { notation: 'compact', maximumFractionDigits: 1 }),
    );
    return {
      line,
      area: line + ' L' + last * 50 + ' 160 L0 160 Z',
      ticks,
      points,
      last,
      total: values.reduce((a, b) => a + b, 0),
    };
  });
}
