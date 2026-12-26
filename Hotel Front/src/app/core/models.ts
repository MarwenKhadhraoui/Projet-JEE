export const ROLES = {
  ADMIN: 'Administrateur',
  RECEPTIONNISTE: 'Réceptionniste',
  COMPTABLE: 'Comptable',
  CLIENT: 'Client',
} as const;
export type Role = keyof typeof ROLES;
export const STATES = {
  EN_ATTENTE: 'En attente',
  CONFIRMEE: 'Confirmée',
  ANNULEE: 'Annulée',
  REFUSEE: 'Refusée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  TERMINE: 'Terminé',
  PAYEE: 'Payée',
  NON_PAYEE: 'Impayée',
  EN_SERVICE: 'En service',
  EN_MAINTENANCE: 'Maintenance',
  HORS_SERVICE: 'Hors service',
  ACTIF: 'Actif',
  INACTIF: 'Inactif',
} as const;
export type State = keyof typeof STATES;
export interface User {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
  actif: boolean;
  dateCreation: string;
}
export interface Login {
  token: string;
  type: string;
  expiresIn: number;
  utilisateur: User;
}
export interface Client {
  id: number;
  nom: string;
  prenom: string;
  cin: string;
  telephone: string;
  adresse: string | null;
  utilisateurId: number | null;
  email: string | null;
}
export interface Category {
  id: number;
  nom: string;
  description: string;
  prixNuit: number;
  capacite: number;
}
export interface Room {
  id: number;
  numero: string;
  etage: number;
  etat: 'EN_SERVICE' | 'EN_MAINTENANCE' | 'HORS_SERVICE';
  categorieId: number;
  categorieNom: string;
  prixNuit: number;
  capacite: number;
}
export interface Guest {
  id: number;
  clientId: number;
  clientNom: string;
  clientPrenom: string;
  chambreNumero: string;
  categorieNom: string;
}
export interface Booking extends Guest {
  dateArrivee: string;
  dateDepart: string;
  dateCreation: string;
  nombrePersonnes: number;
  statut: 'EN_ATTENTE' | 'CONFIRMEE' | 'EN_COURS' | 'ANNULEE' | 'REFUSEE' | 'TERMINEE';
  prixNuit: number;
  nombreNuits: number;
  montantEstime: number;
  chambreId: number;
  receptionnisteId: number;
  receptionnisteNom: string;
  receptionnistePrenom: string;
}
export interface Stay extends Guest {
  reservationId: number;
  dateCheckIn: string;
  dateCheckOut: string | null;
  statut: 'EN_COURS' | 'TERMINE';
  dateArriveePrevue: string;
  dateDepartPrevue: string;
  chambreId: number;
  prixNuit: number;
  totalConsommations: number;
}
export interface Charge {
  id: number;
  sejourId: number;
  dateConsommation: string;
  quantite: number;
  prixUnitaire: number;
  sousTotal: number;
  serviceId: number | null;
  serviceNom: string | null;
  paquetId: number | null;
  paquetNom: string | null;
  typePrestation: string;
}
export interface Line {
  designation: string;
  quantite: number;
  prixUnitaire: number;
  sousTotal: number;
}
export interface Invoice extends Guest {
  numero: string;
  dateEmission: string;
  datePaiement: string | null;
  statut: 'PAYEE' | 'NON_PAYEE';
  sejourId: number;
  reservationId: number;
  dateCheckIn: string;
  dateCheckOut: string;
  montantTotal: number;
  lignes: Line[];
}
export interface Service {
  id: number;
  nom: string;
  description: string;
  prix: number;
  actif: boolean;
}
export interface PackageItem {
  serviceId: number;
  serviceNom: string;
  quantite: number;
  prixUnitaire: number;
  sousTotal: number;
  actif: boolean;
}
export interface Bundle extends Service {
  disponible: boolean;
  prixTotalServices: number;
  economie: number;
  services: PackageItem[];
}
export interface Revenue {
  mois: number;
  montant: number;
}
export interface Dashboard {
  totalChambres: number;
  chambresEnService: number;
  chambresOccupees: number;
  chambresLibres: number;
  chambresEnMaintenance: number;
  chambresHorsService: number;
  tauxOccupation: number;
  reservationsEnAttente: number;
  arriveesDuJour: number;
  departsDuJour: number;
  totalClients: number;
  chiffreAffairesJour: number;
  chiffreAffairesMois: number;
  chiffreAffairesAnnee: number;
  montantEncaisseMois: number;
  montantImpaye: number;
  revenusMensuels: Revenue[];
}
export interface Registry {
  reservations: Booking;
  chambres: Room;
  sejours: Stay;
  clients: Client;
  consommations: Charge;
  factures: Invoice;
  categories: Category;
  services: Service;
  paquets: Bundle;
  utilisateurs: User;
}
export type Kind = keyof Registry;
export type Row = Registry[Kind];
export type Tables = { [K in Kind]: Registry[K][] };
export const blankTables = (): Tables => ({
  reservations: [],
  chambres: [],
  sejours: [],
  clients: [],
  consommations: [],
  factures: [],
  categories: [],
  services: [],
  paquets: [],
  utilisateurs: [],
});
export type Page = Kind | 'accueil' | 'planning' | 'profil';
export const TITLES: Record<Page, string> = {
  accueil: 'Tableau de bord',
  planning: 'Planning',
  reservations: 'Réservations',
  chambres: 'Chambres',
  sejours: 'Séjours',
  clients: 'Clients',
  consommations: 'Consommations',
  factures: 'Factures',
  categories: 'Catégories',
  services: 'Services',
  paquets: 'Paquets',
  utilisateurs: 'Utilisateurs',
  profil: 'Mon profil',
};
export const SINGULAR: Record<Kind, string> = {
  reservations: 'Réservation',
  chambres: 'Chambre',
  sejours: 'Séjour',
  clients: 'Client',
  consommations: 'Consommation',
  factures: 'Facture',
  categories: 'Catégorie',
  services: 'Service',
  paquets: 'Paquet',
  utilisateurs: 'Utilisateur',
};
export const PAGES: Record<Role, Page[]> = {
  ADMIN: [
    'accueil',
    'planning',
    'reservations',
    'sejours',
    'clients',
    'consommations',
    'factures',
    'chambres',
    'categories',
    'services',
    'paquets',
    'utilisateurs',
    'profil',
  ],
  RECEPTIONNISTE: [
    'accueil',
    'planning',
    'reservations',
    'sejours',
    'clients',
    'consommations',
    'factures',
    'chambres',
    'categories',
    'services',
    'paquets',
    'profil',
  ],
  COMPTABLE: ['accueil', 'factures', 'consommations', 'profil'],
  CLIENT: ['chambres', 'consommations', 'services', 'paquets', 'profil'],
};
export const groups = [
  { title: '', keys: ['accueil', 'planning'] },
  { title: 'Réception', keys: ['reservations', 'sejours', 'clients', 'consommations', 'factures'] },
  { title: 'Établissement', keys: ['chambres', 'categories', 'services', 'paquets'] },
  { title: 'Administration', keys: ['utilisateurs'] },
] as { title: string; keys: Page[] }[];
export const ICONS: Record<Page, string> = {
  accueil: 'LayoutDashboard',
  planning: 'CalendarDays',
  reservations: 'CalendarCheck',
  sejours: 'KeyRound',
  clients: 'Users',
  consommations: 'ConciergeBell',
  factures: 'ReceiptText',
  chambres: 'BedDouble',
  categories: 'Layers',
  services: 'Coffee',
  paquets: 'Package',
  utilisateurs: 'UserCog',
  profil: 'CircleUserRound',
};
