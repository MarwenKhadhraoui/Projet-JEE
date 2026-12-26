import { ROLES, STATES, Row, State, Role } from './models';
export const currency = 'TND';
export const label = (v: string) => STATES[v as State] || ROLES[v as Role] || v || '—';
export const money = (n: number, unit = true) =>
  n == null
    ? '—'
    : Number(n).toLocaleString('fr-FR', { maximumFractionDigits: 3 }) + (unit ? ' ' + currency : '');
export function today(offset = 0, base = new Date()) {
  const d = new Date(base.getFullYear(), base.getMonth(), base.getDate() + offset, 12);
  return [
    d.getFullYear(),
    String(d.getMonth() + 1).padStart(2, '0'),
    String(d.getDate()).padStart(2, '0'),
  ].join('-');
}
export const nights = (from: string, to: string) =>
  Math.round((Date.parse(to) - Date.parse(from)) / 86400000);
export const localDate = (s: string) => new Date(s.length === 10 ? s + 'T12:00:00' : s);
export function date(
  s: string | null | undefined,
  format: 'short' | 'long' | 'time' | 'weekday' | 'day' = 'short',
) {
  if (!s) return '—';
  const d = localDate(s);
  const opts: Record<string, Intl.DateTimeFormatOptions> = {
    short: { day: '2-digit', month: 'short', year: 'numeric' },
    long: { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' },
    time: { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' },
    weekday: { weekday: 'short' },
    day: { day: 'numeric', month: 'short' },
  };
  return d.toLocaleString('fr-FR', opts[format]);
}
export const initials = (name: string) =>
  name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part.charAt(0))
    .join('')
    .toUpperCase();
export const normalize = (text: string) =>
  text
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .trim();
export const guest = (row: { clientPrenom: string; clientNom: string }) =>
  row.clientPrenom + ' ' + row.clientNom;
export function titleOf(row: Row): string {
  if ('lignes' in row) return row.numero;
  if ('clientPrenom' in row) return guest(row);
  if ('prenom' in row) return row.prenom + ' ' + row.nom;
  if ('numero' in row) return 'Chambre ' + row.numero;
  if ('nom' in row) return row.nom;
  return row.serviceNom || row.paquetNom || 'Prestation';
}
export const BOOKING_STATUS = ['EN_ATTENTE', 'CONFIRMEE', 'EN_COURS', 'TERMINEE', 'ANNULEE', 'REFUSEE'];
export const ROOM_STATE = ['EN_SERVICE', 'EN_MAINTENANCE', 'HORS_SERVICE'];
