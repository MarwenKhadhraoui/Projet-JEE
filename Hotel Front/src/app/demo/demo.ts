import type { Method, Params } from '../core/api';
import { Booking, Kind, Role, Row } from '../core/models';
import { today } from '../core/format';
import { seed, booking, charge, checkout, dashboard, now, revenue, stay, user } from './data';

// La simulation ne possède ni jeton ni accès réseau. Elle est recréée après la déconnexion.
export class Demo {
  private tables = seed();
  private actor = this.tables.utilisateurs[0];
  private serial = 1000;
  identity(role: Role) {
    this.actor = this.tables.utilisateurs.find((u) => u.role === role && u.actif) || user(role, 0);
    return { ...this.actor };
  }
  private conflict(b: Booking, from: string, to: string) {
    return b.dateArrivee < to && b.dateDepart > from;
  }
  private recalc() {
    for (const s of this.tables.sejours)
      s.totalConsommations = this.tables.consommations
        .filter((c) => c.sejourId === s.id)
        .reduce((a, c) => a + c.sousTotal, 0);
  }
  handle(method: Method, path: string, body: unknown, params: Params): unknown {
    return structuredClone(this.run(method, path, body, params));
  }
  private run(method: Method, path: string, body: unknown, q: Params): unknown {
    const t = this.tables;
    const [, resource, slug, action, extra] = path.split('/');
    const kind = resource as Kind,
      id = Number(slug);
    const rows: Row[] = t[kind];
    const row = rows?.find((r) => r.id === id);
    const input = { ...(body as Record<string, any>) };
    const next = () => ++this.serial;
    const unavailable = () => {
      throw new Error('Cette opération est indisponible dans la démo.');
    };
    if (method === 'GET') {
      if (kind === 'chambres' && slug === 'disponibles') {
        return t.chambres.filter(
          (c) =>
            c.etat === 'EN_SERVICE' &&
            c.capacite >= Number(q['nombrePersonnes']) &&
            !t.reservations.some(
              (b) =>
                b.chambreId === c.id &&
                ['EN_COURS', 'CONFIRMEE'].includes(b.statut) &&
                this.conflict(b, String(q['dateArrivee']), String(q['dateDepart'])),
            ),
        );
      }
      if (resource === 'dashboard') {
        const d = dashboard(t);
        switch (slug) {
          case 'revenus-mensuels':
            return revenue(t, Number(q['annee']));
          case 'chiffre-affaires':
            return action === 'jour'
              ? d.chiffreAffairesJour
              : action === 'mois'
                ? d.chiffreAffairesMois
                : d.chiffreAffairesAnnee;
          case 'montant-encaisse':
            return d.montantEncaisseMois;
          case 'montant-impaye':
            return d.montantImpaye;
          default:
            return d;
        }
      }
      if (path === '/clients/me') return t.clients.find((c) => c.utilisateurId === this.actor.id) || null;
      if (kind === 'sejours' && action === 'consommations') {
        const s = t.sejours.find((s) => s.id === id);
        if (
          !s ||
          (this.actor.role === 'CLIENT' &&
            t.clients.find((c) => c.id === s.clientId)?.utilisateurId !== this.actor.id)
        )
          throw new Error('Ce séjour ne correspond pas à votre compte.');
        return t.consommations.filter((c) => c.sejourId === id);
      }
      if (kind === 'factures' && action === 'verifier') return true;
      if (slug === 'disponibles')
        return rows.filter((r) => 'actif' in r && r.actif && (!('disponible' in r) || r.disponible));
      return slug ? row : rows;
    }
    if (method === 'DELETE') {
      if (!row) return unavailable();
      if (
        (kind === 'clients' &&
          (t.reservations.some((b) => b.clientId === id) || ('utilisateurId' in row && row.utilisateurId))) ||
        (kind === 'chambres' && t.reservations.some((b) => b.chambreId === id)) ||
        (kind === 'categories' && t.chambres.some((c) => c.categorieId === id)) ||
        (kind === 'services' &&
          (t.paquets.some((p) => p.services.some((s) => s.serviceId === id)) ||
            t.consommations.some((c) => c.serviceId === id))) ||
        (kind === 'paquets' && t.consommations.some((c) => c.paquetId === id))
      )
        throw new Error('Cet élément est encore utilisé. Suppression impossible.');
      rows.splice(rows.indexOf(row), 1);
      this.recalc();
      return null;
    }
    if (action === 'check-in') {
      const b = t.reservations.find((b) => b.id === id);
      if (!b || b.statut !== 'CONFIRMEE' || b.dateArrivee > today() || b.dateDepart <= today())
        return unavailable();
      if (t.sejours.some((s) => s.chambreId === b.chambreId && s.statut === 'EN_COURS'))
        throw new Error('La chambre est encore occupée.');
      b.statut = 'EN_COURS';
      const s = stay(b, next(), now());
      t.sejours.unshift(s);
      return s;
    }
    if (action === 'check-out') {
      const s = t.sejours.find((s) => s.id === id);
      if (!s || s.statut !== 'EN_COURS') return unavailable();
      const f = checkout(t, s, next(), now());
      t.factures.unshift(f);
      return f;
    }
    if (kind === 'sejours' && action === 'consommations') {
      const s = t.sejours.find((s) => s.id === id && s.statut === 'EN_COURS');
      if (
        !s ||
        (this.actor.role === 'CLIENT' &&
          t.clients.find((c) => c.id === s.clientId)?.utilisateurId !== this.actor.id)
      )
        throw new Error('Séjour non accessible ou terminé.');
      const list = input['consommations'].map(
        (c: { quantite: number; serviceId: number; paquetId: number }) =>
          charge(t, next(), id, c.quantite, c.serviceId ?? null, c.paquetId ?? null),
      );
      t.consommations.unshift(...list);
      this.recalc();
      return list;
    }
    if (kind === 'consommations' && action === 'quantite') {
      const c = t.consommations.find((c) => c.id === id)!;
      c.quantite = Number(q['quantite']);
      c.sousTotal = c.prixUnitaire * c.quantite;
      this.recalc();
      return c;
    }
    if (kind === 'factures' && action === 'payer') {
      const f = t.factures.find((f) => f.id === id)!;
      f.statut = 'PAYEE';
      f.datePaiement = now();
      return f;
    }
    if (kind === 'clients' && action) {
      const c = t.clients.find((c) => c.id === id)!;
      const account = t.utilisateurs.find((u) => u.id === Number(extra));
      if (account && (account.nom !== c.nom || account.prenom !== c.prenom))
        throw new Error('Le nom et le prénom du compte doivent correspondre au client.');
      c.utilisateurId = account?.id ?? null;
      c.email = account?.email ?? null;
      return c;
    }
    if (kind === 'reservations') {
      let b = t.reservations.find((b) => b.id === id);
      if (!action) {
        const v = input;
        b = booking(
          t,
          b?.id || next(),
          v['clientId'],
          v['chambreId'],
          v['dateArrivee'],
          v['dateDepart'],
          v['nombrePersonnes'],
          b?.statut || 'EN_ATTENTE',
          b?.dateCreation || now(),
        );
      }
      if (!b) return unavailable();
      if (action === 'confirmer' || !action) {
        if (
          t.reservations.some(
            (r) =>
              r.id !== b!.id &&
              r.chambreId === b!.chambreId &&
              ['CONFIRMEE', 'EN_COURS'].includes(r.statut) &&
              this.conflict(r, b!.dateArrivee, b!.dateDepart),
          )
        )
          throw new Error('Chambre indisponible sur cette période.');
      }
      if (action)
        b.statut = action === 'confirmer' ? 'CONFIRMEE' : action === 'annuler' ? 'ANNULEE' : 'REFUSEE';
      else if (row) Object.assign(row, b);
      else t.reservations.unshift(b);
      if (b.statut === 'CONFIRMEE')
        for (const x of t.reservations) {
          if (
            x.statut === 'EN_ATTENTE' &&
            x.chambreId === b.chambreId &&
            this.conflict(x, b.dateArrivee, b.dateDepart)
          )
            x.statut = 'REFUSEE';
        }
      return b;
    }
    if (action && row && 'actif' in row) {
      if (kind === 'utilisateurs' && id === this.actor.id)
        throw new Error('Vous ne pouvez pas désactiver votre compte.');
      row.actif = action === 'activer';
      if ('disponible' in row) row.disponible = row.actif;
      return row;
    }
    if (!rows) return unavailable();
    if (kind === 'chambres') {
      const cat = t.categories.find((c) => c.id === input['categorieId'])!;
      Object.assign(input, { categorieNom: cat.nom, prixNuit: cat.prixNuit, capacite: cat.capacite });
      if (t.chambres.some((c) => c.numero === input['numero'] && c.id !== id))
        throw new Error('Ce numéro est déjà utilisé.');
      if (
        input['etat'] !== 'EN_SERVICE' &&
        t.reservations.some((r) => r.chambreId === id && ['CONFIRMEE', 'EN_COURS'].includes(r.statut))
      )
        throw new Error('La chambre est occupée ou réservée.');
    }
    if (kind === 'paquets') {
      const parts = input['services'].map((x: { serviceId: number; quantite: number }) => {
        const s = t.services.find((s) => s.id === x.serviceId)!;
        return {
          ...x,
          serviceNom: s.nom,
          prixUnitaire: s.prix,
          sousTotal: s.prix * x.quantite,
          actif: s.actif,
        };
      });
      const total = parts.reduce((a: number, x: { sousTotal: number }) => a + x.sousTotal, 0);
      Object.assign(input, {
        services: parts,
        prixTotalServices: total,
        economie: total - input['prix'],
        disponible: row && 'actif' in row ? row.actif : true,
      });
    }
    delete input['motDePasse'];
    if (row) {
      Object.assign(row, input);
      return row;
    }
    const added = {
      id: next(),
      ...input,
      ...(['paquets', 'services', 'utilisateurs'].includes(kind) ? { actif: true } : {}),
      ...(kind === 'utilisateurs' ? { dateCreation: now() } : {}),
      ...(kind === 'clients' ? { utilisateurId: null, email: null } : {}),
    };
    rows.unshift(added as Row);
    return added;
  }
}
