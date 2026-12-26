import { test, expect, Page } from '@playwright/test';

const errors = new WeakMap<Page, string[]>();
test.beforeEach(async ({ page }) => {
  errors.set(page, []);
  page.on('pageerror', (e) => errors.get(page)!.push(e.message));
  page.on('console', (msg) => {
    if (msg.type() === 'error' && msg.text().includes('ERROR')) errors.get(page)!.push(msg.text());
  });
  await page.goto('/');
  await page.getByRole('button', { name: 'Explorer la démo' }).click();
  await expect(page.locator('h1')).toHaveText('Tableau de bord');
});
test.afterEach(({ page }) => expect(errors.get(page)).toEqual([]));

async function role(page: Page, role: string) {
  await page.getByRole('button', { name: 'Mode démo' }).click();
  await page.getByRole('dialog').getByRole('button', { name: role, exact: true }).click();
  await expect(page.locator('.account')).toContainText(role);
}
test('le tableau de bord et le planning utilisent les données de la démo', async ({ page }) => {
  const year = new Date().getFullYear();
  await page.getByLabel('Année des revenus').selectOption(String(year - 1));
  await page.getByText('Voir le planning').click();
  await expect(page.locator('.plan-row:not(.plan-first)')).toHaveCount(32);
  await page.getByLabel('Semaine suivante').click();
  await page.getByLabel('Chambre ou catégorie').fill('101');
  await expect(page.locator('.plan-row:not(.plan-first)')).toHaveCount(1);
  await page.keyboard.press('Control+k');
  await page.getByLabel('Recherche globale').fill('EL AMRI');
  await page.locator('dialog button').filter({ hasText: 'Client #1' }).click();
  await expect(page.locator('dialog')).toContainText('Nour El Amri');
  await page.keyboard.press('Escape');
  await expect(page.locator('dialog')).toHaveCount(0);
});

test('la réception peut réserver et confirmer sans accès à l’administration', async ({ page }) => {
  await role(page, 'Réceptionniste');
  await expect(page.locator('nav')).not.toContainText('Utilisateurs');
  await page.getByText('Nouvelle réservation').click();
  await page.locator('select[name=clientId]').selectOption({ index: 1 });
  await page.locator('select[name=chambreId]').selectOption({ index: 1 });
  await expect(page.locator('.estimate')).toContainText('TND');
  await page.getByText('Enregistrer', { exact: true }).click();
  const request = page.locator('tbody tr').filter({ hasText: 'Nour El Amri' });
  await expect(request).toContainText('En attente');
  await request.click();
  await page.getByText('Confirmer', { exact: true }).click();
  await page.getByRole('button', { name: 'Confirmer la réservation' }).click();
  await expect(request).toContainText('Confirmée');
  await page.goto('/#/utilisateurs');
  await expect(page.locator('h1')).toHaveText('Tableau de bord');
});
test('le client consulte uniquement les consommations de son propre séjour', async ({ page }) => {
  await role(page, 'Client');
  await expect(page.locator('h1')).toHaveText('Chambres');
  await page.locator('nav').getByText('Consommations').click();
  await page.getByLabel('N° de séjour').fill('2');
  await page.getByText('Consulter', { exact: true }).click();
  await expect(page.getByRole('alert')).toContainText('compte');
  await page.getByLabel('N° de séjour').fill('1');
  await page.getByText('Consulter', { exact: true }).click();
  await page.getByText('Ajouter une consommation').click();
  await page.locator('select[name=offre]').selectOption({ index: 2 });
  await page.getByText('Enregistrer', { exact: true }).click();
  await expect(page.locator('tbody tr')).toHaveCount(2);
  await expect(page.locator('tbody tr').first()).toContainText('Massage');
});
test('le comptable vérifie et encaisse une facture', async ({ page }) => {
  await role(page, 'Comptable');
  await page.locator('nav').getByText('Factures').click();
  await page.getByLabel('Filtrer par statut').selectOption('NON_PAYEE');
  await page.locator('tbody tr').first().click();
  await page.getByText('Vérifier', { exact: true }).click();
  await expect(page.locator('dialog')).toContainText('cohérents');
  await page.getByText('Encaisser', { exact: true }).click();
  await page.getByRole('button', { name: 'Marquer comme payée' }).click();
  await expect(page.locator('tbody tr')).toHaveCount(2);
});
test('sur téléphone, chaque page tient dans la largeur disponible', async ({ page }) => {
  await page.setViewportSize({ width: 375, height: 812 });
  for (const route of [
    'accueil',
    'planning',
    'chambres',
    'categories',
    'reservations',
    'sejours',
    'consommations',
    'clients',
    'factures',
    'services',
    'paquets',
    'utilisateurs',
    'profil',
  ]) {
    await page.goto('/#/' + route);
    await page.waitForTimeout(100);
    expect(await page.evaluate(() => document.documentElement.scrollWidth), route).toBeLessThanOrEqual(375);
  }
  await page.getByLabel('Ouvrir le menu').click();
  await page.getByRole('button', { name: 'Déconnexion' }).click();
  await expect(page.locator('h1')).toHaveText('Bienvenue');
});
test('modification des dates, tarif et contrôle de la capacité', async ({ page }) => {
  await role(page, 'Réceptionniste');
  await page.getByText('Nouvelle réservation').click();
  const arrival = page.locator('input[name=dateArrivee]');
  const departure = page.locator('input[name=dateDepart]');
  const d = new Date();
  d.setDate(d.getDate() + 10);
  const iso = () =>
    [d.getFullYear(), String(d.getMonth() + 1).padStart(2, '0'), String(d.getDate()).padStart(2, '0')].join(
      '-',
    );
  await arrival.fill(iso());
  d.setDate(d.getDate() + 1);
  await expect(departure).toHaveValue(iso());
  await page.locator('select[name=clientId]').selectOption({ index: 1 });
  await page.locator('select[name=chambreId]').selectOption({ index: 1 });
  await expect(page.locator('.estimate')).toContainText('1 nuit × 180 TND');
  await page.locator('input[name=nombrePersonnes]').fill('6');
  await expect(page.getByRole('button', { name: 'Enregistrer', exact: true })).toBeDisabled();
  await expect(page.locator('select[name=chambreId] option')).toHaveCount(1);
});
test('la connexion gère l’échec puis l’expiration de session', async ({ page }) => {
  await page.getByRole('button', { name: 'Déconnexion' }).click();
  await page.route('**/api/auth/login', (route) =>
    route.fulfill({ status: 401, json: { message: 'Échec' } }),
  );
  await page.locator('input[name=email]').fill('essai@rivage.example');
  await page.locator('input[name=password]').fill('exemple-uniquement');
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page.getByRole('alert')).toContainText('incorrect');
  await page.evaluate(() =>
    sessionStorage.setItem(
      'rivage.session',
      JSON.stringify({ token: 'exemple', expiresAt: Date.now() - 1000 }),
    ),
  );
  await page.reload();
  await expect(page.getByRole('alert')).toContainText('expiré');
  expect(await page.evaluate(() => sessionStorage.getItem('rivage.session'))).toBeNull();
});
