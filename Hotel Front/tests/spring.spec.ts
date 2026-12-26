import { test, expect } from '@playwright/test';

// Ce parcours crée des données métier. Il est réservé à une base de test vierge et jetable.
const email = process.env['RIVAGE_TEST_ADMIN'];
const password = process.env['RIVAGE_TEST_PASSWORD'];
if (process.env['RIVAGE_TEST_DB'] === 'jetable' && email && password) {
  test('Spring Boot · comptes, arrivée, consommation du client, départ et encaissement', async ({ page }) => {
    test.setTimeout(95000);
    page.setDefaultTimeout(6500);
    const errors: string[] = [];
    page.on('pageerror', (e) => errors.push(e.message));
    page.on('response', (res) => {
      if (res.url().includes('/api/') && res.status() >= 400)
        errors.push(res.status() + ' ' + new URL(res.url()).pathname);
    });
    const button = (name: string) => page.getByRole('button', { name, exact: true }).click();
    const nav = (name: string) => page.locator('nav').getByText(name, { exact: true }).click();
    const fill = async (data: Record<string, string>) => {
      for (const [k, v] of Object.entries(data)) await page.locator('dialog [name="' + k + '"]').fill(v);
    };
    const select = (key: string, i = 1) =>
      page.locator('dialog select[name="' + key + '"]').selectOption({ index: i });
    const save = async () => {
      await button('Enregistrer');
      await expect(page.locator('dialog')).toHaveCount(0);
    };
    const login = async (login: string, home = 'Tableau de bord') => {
      await page.locator('input[name=email]').fill(login);
      await page.locator('input[name=password]').fill(password);
      await button('Se connecter');
      await expect(page.locator('h1')).toHaveText(home);
      await expect(page.getByLabel('Actualiser')).toBeEnabled();
      expect(errors).toEqual([]);
    };
    const row = async () => page.locator('tbody tr').first().click();
    await page.goto('/');
    await login(email);
    await page.reload();
    await expect(page.locator('h1')).toHaveText('Tableau de bord');
    await nav('Catégories');
    await button('Nouvelle catégorie');
    await fill({ nom: 'Jardin', capacite: '2', prixNuit: '185.5' });
    await save();
    await nav('Chambres');
    await button('Ajouter une chambre');
    await fill({ numero: 'A15', etage: '1' });
    await select('categorieId');
    await save();
    await nav('Services');
    await button('Nouveau service');
    await fill({ nom: 'Thé', prix: '4.25' });
    await save();
    await nav('Paquets');
    await button('Nouveau paquet');
    await fill({ nom: 'Duo', prix: '8', qty0: '2' });
    await select('service0');
    await save();
    await nav('Utilisateurs');
    const accounts = [
      ['reception', 'Réceptionniste'],
      ['client', 'Client'],
      ['compta', 'Comptable'],
    ];
    for (const [name, role] of accounts) {
      await button('Nouvel utilisateur');
      await fill({ nom: 'Rivage', prenom: name, email: name + '@rivage.example', motDePasse: password });
      await page.locator('select[name=role]').selectOption({ label: role });
      await save();
    }
    await nav('Clients');
    await button('Nouveau client');
    await fill({ nom: 'Rivage', prenom: 'client', cin: 'TEST-RIVAGE', telephone: '+21620000000' });
    await save();
    await row();
    await button('Associer un compte');
    await select('utilisateurId');
    await save();
    await button('Déconnexion');
    await login('reception@rivage.example');
    await button('Nouvelle réservation');
    await select('clientId');
    await select('chambreId');
    await expect(page.locator('.estimate')).toContainText('185,5');
    await save();
    await row();
    await button('Confirmer');
    await button('Confirmer la réservation');
    await expect(page.locator('tbody')).toContainText('Confirmée');
    await row();
    await button('Enregistrer l’arrivée');
    await button('Enregistrer l’arrivée');
    await expect(page.locator('dialog h2')).toHaveText('Séjour n° 1');
    await button('Fermer');
    await button('Déconnexion');
    await login('client@rivage.example', 'Chambres');
    await nav('Consommations');
    await page.getByLabel('N° de séjour').fill('1');
    await button('Consulter');
    await button('Ajouter une consommation');
    await select('offre');
    await fill({ quantite: '2' });
    await save();
    await expect(page.locator('tbody')).toContainText('8,5 TND');
    await button('Déconnexion');
    await login('reception@rivage.example');
    await nav('Séjours');
    await row();
    await button('Enregistrer le départ');
    await button('Enregistrer le départ');
    await expect(page.locator('dialog .estimate')).toContainText('194 TND');
    await button('Fermer');
    await button('Déconnexion');
    await login('compta@rivage.example');
    await nav('Factures');
    await row();
    await button('Vérifier');
    await expect(page.locator('dialog')).toContainText('cohérents');
    await button('Encaisser');
    await button('Marquer comme payée');
    await expect(page.locator('tbody')).toContainText('Payée');
    expect(errors).toEqual([]);
  });
}
