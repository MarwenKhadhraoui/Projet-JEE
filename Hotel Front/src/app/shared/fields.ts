import { date, label, money, titleOf, guest } from '../core/format';
import { Kind, Row, State } from '../core/models';

export const columns: Record<Kind, string[]> = {
  reservations: ['Client', 'Chambre', 'Arrivée', 'Départ', 'Montant', 'Statut'],
  sejours: ['Client', 'Chambre', 'Arrivée réelle', 'Départ prévu', 'Consommations', 'Statut'],
  chambres: ['Chambre', 'Catégorie', 'Étage', 'Capacité', 'Prix par nuit', 'État'],
  categories: ['Catégorie', 'Capacité', 'Prix par nuit', 'Description'],
  clients: ['Client', 'CIN', 'Téléphone', 'E-mail', 'Adresse'],
  consommations: ['Prestation', 'Séjour', 'Date', 'Quantité', 'Prix unitaire', 'Total'],
  services: ['Service', 'Description', 'Prix', 'Statut'],
  paquets: ['Paquet', 'Services inclus', 'Prix', 'Économie', 'Statut'],
  factures: ['N° de facture', 'Client', 'Émission', 'Montant', 'Statut'],
  utilisateurs: ['Utilisateur', 'E-mail', 'Rôle', 'Création', 'Statut'],
};

export function status(row: Row): State | null {
  if ('statut' in row) return row.statut;
  if ('etat' in row) return row.etat;
  if ('actif' in row) return row.actif ? 'ACTIF' : 'INACTIF';
  return null;
}
export function cells(row: Row): string[] {
  const first = titleOf(row);
  const last = label(status(row) || '');
  if ('lignes' in row) return [first, guest(row), date(row.dateEmission), money(row.montantTotal), last];
  if ('dateArrivee' in row)
    return [
      first,
      row.chambreNumero,
      date(row.dateArrivee),
      date(row.dateDepart),
      money(row.montantEstime),
      last,
    ];
  if ('dateCheckIn' in row)
    return [
      first,
      row.chambreNumero,
      date(row.dateCheckIn, 'time'),
      date(row.dateDepartPrevue),
      money(row.totalConsommations),
      last,
    ];
  if ('numero' in row)
    return [first, row.categorieNom, String(row.etage), row.capacite + ' pers.', money(row.prixNuit), last];
  if ('cin' in row) return [first, row.cin, row.telephone, row.email || '—', row.adresse || '—'];
  if ('dateConsommation' in row)
    return [
      first,
      '#' + row.sejourId,
      date(row.dateConsommation, 'time'),
      String(row.quantite),
      money(row.prixUnitaire),
      money(row.sousTotal),
    ];
  if ('role' in row) return [first, row.email, label(row.role), date(row.dateCreation), last];
  if ('services' in row)
    return [
      first,
      row.services.map((s) => s.quantite + ' × ' + s.serviceNom).join(', '),
      money(row.prix),
      money(row.economie),
      last,
    ];
  if ('capacite' in row) return [first, row.capacite + ' pers.', money(row.prixNuit), row.description || '—'];
  return [first, row.description || '—', money(row.prix), last];
}
export function details(kind: Kind, row: Row): [string, string][] {
  const values = cells(row);
  const fields: [string, string][] = columns[kind].map((name, i) => [name, values[i]]);
  if ('dateArrivee' in row)
    fields.push(
      ['Catégorie', row.categorieNom],
      ['Personnes', String(row.nombrePersonnes)],
      ['Nuits', String(row.nombreNuits)],
      ['Prix par nuit', money(row.prixNuit)],
      ['Enregistrée le', date(row.dateCreation, 'time')],
      ['Réceptionniste', row.receptionnistePrenom + ' ' + row.receptionnisteNom],
    );
  if ('dateCheckIn' in row)
    fields.push(['Réservation', '#' + row.reservationId], ['Départ réel', date(row.dateCheckOut, 'time')]);
  if ('lignes' in row)
    fields.push(
      ['Chambre', row.chambreNumero],
      ['Séjour', '#' + row.sejourId],
      ['Paiement', date(row.datePaiement, 'time')],
    );
  if ('services' in row)
    fields.push(
      ['Description', row.description || '—'],
      ['Disponibilité', row.disponible ? 'Disponible' : 'Indisponible'],
    );
  return fields;
}
