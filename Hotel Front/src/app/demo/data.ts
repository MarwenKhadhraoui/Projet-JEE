import { Booking, Charge, Dashboard, Invoice, Role, Tables, User, blankTables, Stay } from '../core/models';
import { today, nights } from '../core/format';

const people = [
  'Inès Ben Salem',
  'Sami Gharbi',
  'Yasmine Bouaziz',
  'Nour El Amri',
  'Louis Martin',
  'Amal Trabelsi',
  'Karim Ayari',
  'Sarah Laurent',
  'Adam Mansour',
  'Leïla Ben Ali',
  'Hugo Meyer',
  'Aziz Haddad',
  'Lina Saïd',
  'Salim Chaabane',
  'Sofia Conti',
  'Marion Dubois',
  'Tarek Ben Amor',
  'Léa Moreau',
  'Maya Abbès',
  'Hatem Lemaire',
  'Amine Nouri',
  'Clara Blanc',
  'Sarra Bellil',
  'Julien Petit',
  'Hana Khelifi',
  'Victor Garcia',
  'Salma Ferchichi',
  'Malek Baccar',
  'Isabelle Costa',
  'Nina Ben Salah',
  'Malik Belhadj',
  'Emma Rousseau',
  'Youssef Trabelsi',
  'Omar Mansouri',
  'Marie Girard',
  'Lilia Bensaïd',
  'Adel Dridi',
  'Élodie Bernard',
  'Hiba Rezgui',
  'Camille Lefort',
  'Yassine Mejri',
  'Amira Zidi',
  'Léon Boyer',
  'Asma Ben Romdhane',
  'Ilyes Chérif',
];
const person = (i: number) => ({
  prenom: people[i].split(' ')[0],
  nom: people[i].slice(people[i].indexOf(' ') + 1),
});
export const now = () => today() + 'T' + new Date().toTimeString().slice(0, 8);
export function user(role: Role, i: number): User {
  return {
    id: i + 1,
    ...person(i),
    email: 'exemple' + (i + 1) + '@rivage.example',
    role,
    actif: true,
    dateCreation: today(-175),
  };
}
export function booking(
  t: Tables,
  id: number,
  clientId: number,
  chambreId: number,
  dateArrivee: string,
  dateDepart: string,
  nombrePersonnes: number,
  statut: Booking['statut'],
  dateCreation: string,
): Booking {
  const room = t.chambres.find((r) => r.id === chambreId)!;
  const client = t.clients.find((r) => r.id === clientId)!;
  if (!room || !client) throw new Error('Choisissez une chambre et un client.');
  const nombreNuits = nights(dateArrivee, dateDepart);
  return {
    id,
    clientId,
    chambreId,
    dateArrivee,
    dateDepart,
    nombreNuits,
    nombrePersonnes,
    statut,
    dateCreation,
    clientNom: client.nom,
    clientPrenom: client.prenom,
    chambreNumero: room.numero,
    categorieNom: room.categorieNom,
    prixNuit: room.prixNuit,
    montantEstime: room.prixNuit * nombreNuits,
    receptionnisteId: 2,
    receptionnisteNom: 'Gharbi',
    receptionnistePrenom: 'Sami',
  };
}
export function stay(b: Booking, id: number, dateCheckIn: string): Stay {
  const { chambreId, chambreNumero, categorieNom, clientId, clientPrenom, clientNom, prixNuit } = b;
  return {
    id,
    reservationId: b.id,
    dateCheckIn,
    dateCheckOut: null,
    statut: 'EN_COURS',
    dateArriveePrevue: b.dateArrivee,
    dateDepartPrevue: b.dateDepart,
    totalConsommations: 0,
    chambreId,
    chambreNumero,
    categorieNom,
    clientId,
    clientPrenom,
    clientNom,
    prixNuit,
  };
}
export function charge(
  t: Tables,
  id: number,
  sejourId: number,
  quantite: number,
  serviceId: number | null,
  paquetId: number | null,
): Charge {
  const service = t.services.find((s) => s.id === serviceId),
    paquet = t.paquets.find((p) => p.id === paquetId);
  const item = service || paquet;
  if (!item) throw new Error('Prestation introuvable.');
  return {
    id,
    sejourId,
    quantite,
    dateConsommation: now(),
    prixUnitaire: item.prix,
    sousTotal: item.prix * quantite,
    serviceId,
    paquetId,
    serviceNom: service?.nom || null,
    paquetNom: paquet?.nom || null,
    typePrestation: service ? 'SERVICE' : 'PAQUET',
  };
}
export function checkout(t: Tables, s: Stay, id: number, dateEmission: string): Invoice {
  const b = t.reservations.find((b) => b.id === s.reservationId)!;
  s.statut = 'TERMINE';
  s.dateCheckOut = dateEmission;
  b.statut = 'TERMINEE';
  const lignes = [
    {
      designation: 'Hébergement · Chambre ' + s.chambreNumero,
      quantite: b.nombreNuits,
      prixUnitaire: b.prixNuit,
      sousTotal: b.montantEstime,
    },
    ...t.consommations
      .filter((c) => c.sejourId === s.id)
      .map((c) => ({
        designation: c.serviceNom || c.paquetNom!,
        quantite: c.quantite,
        prixUnitaire: c.prixUnitaire,
        sousTotal: c.sousTotal,
      })),
  ];
  const { clientId, clientNom, clientPrenom, chambreNumero, categorieNom, dateCheckIn, reservationId } = s;
  return {
    id,
    numero: 'FAC-' + dateEmission.slice(0, 4) + '-' + String(id).padStart(4, '0'),
    dateEmission,
    datePaiement: null,
    statut: 'NON_PAYEE',
    sejourId: s.id,
    reservationId,
    dateCheckIn,
    dateCheckOut: dateEmission,
    clientId,
    clientNom,
    clientPrenom,
    chambreNumero,
    categorieNom,
    montantTotal: lignes.reduce((a, l) => a + l.sousTotal, 0),
    lignes,
  };
}
export function seed() {
  const t = blankTables();
  t.utilisateurs = (['ADMIN', 'RECEPTIONNISTE', 'COMPTABLE', 'CLIENT'] as Role[]).map(user);
  t.clients = people
    .slice(3)
    .map((_, i) => ({
      id: i + 1,
      ...person(i + 3),
      cin: 'DEMO-' + (1000 + i),
      telephone: '+2162000' + String(i).padStart(4, '0'),
      adresse: ['Tunis', 'Sousse', 'Sfax', 'Paris', 'Nabeul'][i % 5],
      utilisateurId: i === 0 ? 4 : null,
      email: i === 0 ? t.utilisateurs[3].email : null,
    }));
  t.categories = ['Double classique', 'Deluxe vue mer', 'Suite junior', 'Suite familiale'].map((nom, i) => ({
    id: i + 1,
    nom,
    description: ['Côté jardin', 'Balcon privé', 'Salon et terrasse', 'Deux chambres communicantes'][i],
    prixNuit: [180, 260, 390, 520][i],
    capacite: [2, 2, 3, 5][i],
  }));
  t.chambres = Array.from({ length: 32 }, (_, i) => {
    const c = t.categories[i % 4],
      etage = Math.floor(i / 8) + 1;
    return {
      id: i + 1,
      numero: String(etage * 100 + (i % 8) + 1),
      etage,
      categorieId: c.id,
      categorieNom: c.nom,
      prixNuit: c.prixNuit,
      capacite: c.capacite,
      etat: i === 31 ? 'HORS_SERVICE' : i >= 29 ? 'EN_MAINTENANCE' : 'EN_SERVICE',
    };
  });
  t.services = [
    'Petit-déjeuner',
    'Massage relaxant',
    'Navette aéroport',
    'Dîner au restaurant',
    'Accès au spa',
    'Blanchisserie',
  ].map((nom, i) => ({
    id: i + 1,
    nom,
    description: [
      'Buffet de 7 h à 10 h',
      'Soin de 45 minutes',
      'Sur réservation',
      'Menu du jour',
      'Hammam et piscine',
      'Par article',
    ][i],
    prix: [32, 120, 65, 75, 45, 12][i],
    actif: true,
  }));
  t.paquets = [
    {
      id: 1,
      nom: 'Escale bien-être',
      description: 'Massage et accès au spa',
      prix: 145,
      prixTotalServices: 165,
      economie: 20,
      actif: true,
      disponible: true,
      services: [t.services[1], t.services[4]].map((s) => ({
        serviceId: s.id,
        serviceNom: s.nom,
        quantite: 1,
        prixUnitaire: s.prix,
        sousTotal: s.prix,
        actif: true,
      })),
    },
  ];
  for (let i = 0; i < 22; i++) {
    const b = booking(
      t,
      100 + i,
      i + 1,
      i + 1,
      today(-1 - (i % 4)),
      today(i < 20 && i % 4 === 1 ? 0 : 1 + (i % 5)),
      2,
      'EN_COURS',
      today(-12 - i) + 'T10:14:00',
    );
    t.reservations.push(b);
    const s = stay(b, i + 1, b.dateArrivee + 'T14:32:00');
    const c = charge(t, i + 1, s.id, 1 + (i % 2), 1 + (i % 6), null);
    s.totalConsommations = c.sousTotal;
    t.sejours.push(s);
    t.consommations.push(c);
  }
  for (let i = 0; i < 10; i++) {
    const b = booking(
      t,
      80 + i,
      33 + i,
      i + 2,
      today(-9 - i),
      today(-5 - i),
      1,
      'EN_COURS',
      today(-25 - i) + 'T10:14:00',
    );
    t.reservations.push(b);
    const s = stay(b, 50 + i, b.dateArrivee + 'T14:32:00');
    t.sejours.push(s);
    const f = checkout(t, s, 700 - i, b.dateDepart + 'T10:15:00');
    if (i >= 3) {
      f.statut = 'PAYEE';
      f.datePaiement = f.dateEmission;
    }
    t.factures.push(f);
  }
  const status: Booking['statut'][] = [
    'CONFIRMEE',
    'EN_ATTENTE',
    'CONFIRMEE',
    'ANNULEE',
    'EN_ATTENTE',
    'CONFIRMEE',
    'CONFIRMEE',
    'CONFIRMEE',
    'CONFIRMEE',
    'EN_ATTENTE',
  ];
  status.forEach((st, i) => {
    const start = st === 'CONFIRMEE' ? 0 : 2 + (i % 4);
    t.reservations.push(
      booking(
        t,
        250 - i,
        i + 23,
        [23, 23, 25, 26, 27, 28, 29, 24, 26, 27][i],
        today(start),
        today(start + 2 + (i % 4)),
        2,
        st,
        today(-i - 1) + 'T14:12:00',
      ),
    );
  });
  return t;
}
export function revenue(t: Tables, year: number) {
  const d = new Date(),
    current = d.getFullYear();
  const history = [12300, 14100, 12800, 17500, 16200, 21200, 28000, 25400, 20400, 22500, 19800, 24700];
  return history.map((n, i) => {
    const period = year + '-' + String(i + 1).padStart(2, '0');
    const amount =
      year > current || (year === current && i > d.getMonth())
        ? 0
        : year === current
          ? n
          : year >= current - 5
            ? Math.round(n * (1 - 0.08 * (current - year)))
            : 0;
    return {
      mois: i + 1,
      montant:
        amount +
        t.factures.filter((f) => f.dateEmission.startsWith(period)).reduce((a, f) => a + f.montantTotal, 0),
    };
  });
}
export function dashboard(t: Tables): Dashboard {
  const chambresEnService = t.chambres.filter((c) => c.etat === 'EN_SERVICE').length;
  const chambresOccupees = t.sejours.filter((s) => s.statut === 'EN_COURS').length;
  const revenusMensuels = revenue(t, new Date().getFullYear());
  const chiffreAffairesMois = revenusMensuels[new Date().getMonth()].montant;
  const sum = (rows: Invoice[]) => rows.reduce((a, f) => a + f.montantTotal, 0);
  return {
    totalChambres: t.chambres.length,
    chambresEnService,
    chambresOccupees,
    chambresLibres: chambresEnService - chambresOccupees,
    chambresEnMaintenance: t.chambres.filter((c) => c.etat === 'EN_MAINTENANCE').length,
    chambresHorsService: t.chambres.filter((c) => c.etat === 'HORS_SERVICE').length,
    tauxOccupation: chambresEnService ? (chambresOccupees / chambresEnService) * 100 : 0,
    arriveesDuJour: t.reservations.filter((b) => b.dateArrivee === today() && b.statut === 'CONFIRMEE')
      .length,
    departsDuJour: t.reservations.filter((b) => b.dateDepart === today() && b.statut === 'EN_COURS').length,
    reservationsEnAttente: t.reservations.filter((b) => b.statut === 'EN_ATTENTE').length,
    totalClients: t.clients.length,
    chiffreAffairesJour: sum(t.factures.filter((f) => f.dateEmission.startsWith(today()))),
    chiffreAffairesMois,
    chiffreAffairesAnnee: revenusMensuels.reduce((a, r) => a + r.montant, 0),
    montantEncaisseMois: sum(t.factures.filter((f) => f.datePaiement?.startsWith(today().slice(0, 7)))),
    montantImpaye: sum(t.factures.filter((f) => f.statut === 'NON_PAYEE')),
    revenusMensuels,
  };
}
