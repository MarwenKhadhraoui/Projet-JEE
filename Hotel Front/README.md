# Rivage · Frontend Angular pour la gestion hôtelière

Projet Angular 21 en français conçu pour le backend Spring Boot `com.hotel.management`. Le nom Rivage, le logo et le paysage sont des éléments de démonstration. Les prix sont affichés en dinars tunisiens avec jusqu’à trois décimales.

## Démarrage rapide

Installer Node.js 22.12 ou ultérieur de la branche 22, ou Node.js 24. Ouvrir un terminal dans le dossier contenant ce fichier et `package.json`, puis exécuter ces deux commandes. Le CLI Angular est installé avec le projet. Pour un aperçu immédiat hors ligne, ouvrir directement `Rivage-Demo.html` dans un navigateur.

```sh
npm ci
npm start
```

Ouvrir [http://localhost:4200](http://localhost:4200). Cliquer sur **Explorer la démo** pour tester sans serveur, ou se connecter avec un compte de l’API. En mode démo, **Mode démo** dans la barre latérale permet de changer de rôle. Les données sont fictives, conservées en mémoire et réinitialisées au rechargement ou à la déconnexion. Aucun identifiant de l’hôtel n’est nécessaire pour cette simulation.

## Utilisation avec Spring Boot

1. Utiliser le projet Java fourni dans `management.zip` avec un JDK 21 et une base MySQL `hotel_db`. Le projet Java reste séparé de ce frontend.
2. Configurer dans le processus Java les variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` et `SPRING_DATASOURCE_PASSWORD` selon l’installation MySQL. Le backend lit également `JWT_SECRET`, une valeur Base64 représentant au moins 32 octets. Ces variables n’ont aucune place dans les fichiers Angular.
3. Pour créer le tout premier administrateur sur une base vide, définir `ADMIN_ENABLED=true`, `ADMIN_EMAIL` et `ADMIN_PASSWORD` pour le premier démarrage. Une fois le compte créé, rétablir `ADMIN_ENABLED=false`.
4. Démarrer `ManagementApplication` dans l’IDE, ou exécuter `./mvnw spring-boot:run` depuis le dossier Java. Sous Windows, utiliser `.\mvnw.cmd spring-boot:run`.
5. Démarrer Angular dans un second terminal et utiliser l’adresse e-mail et le mot de passe du compte. Les requêtes vers `/api/**` sont transmises à `http://localhost:8080` par `proxy.conf.json`. Si le serveur écoute ailleurs, modifier la cible puis relancer `npm start`.

Le jeton Bearer est conservé dans le stockage de session de l’onglet. Au rechargement, Angular demande le profil au backend via `GET /api/auth/me`. Une réponse 401 sur une session active renvoie à la connexion. Les autorisations restent contrôlées par Spring Security.

## Essayer un séjour complet

| Profil | Parcours |
| --- | --- |
| Administrateur | Dans **Catégories**, créer un tarif. Dans **Chambres**, ajouter une chambre en service. Ajouter un service, puis créer les comptes nécessaires sous **Utilisateurs**. |
| Réceptionniste | Créer la fiche du client. Cliquer sur **Nouvelle réservation**, saisir les dates, choisir une chambre et enregistrer. Ouvrir la ligne créée puis confirmer. |
| Réceptionniste | À partir du jour d’arrivée et avant la date de départ, ouvrir la réservation confirmée et cliquer sur **Enregistrer l’arrivée**. Relever le numéro du séjour. |
| Client | Après association de la fiche client à son compte par l’administrateur, ouvrir **Consommations** et saisir le numéro du séjour fourni par la réception. Dans la démo, utiliser le numéro 1. |
| Réceptionniste | Depuis **Séjours**, ajouter une prestation si nécessaire puis enregistrer le départ. Spring Boot génère et renvoie la facture. |
| Comptable | Ouvrir **Factures**, sélectionner la facture, vérifier les calculs puis enregistrer le règlement. Le bouton **Imprimer** permet aussi de choisir une sortie PDF dans le navigateur. |

L’administrateur consulte les réservations. Seul le réceptionniste les crée et les confirme. Les demandes en attente ne bloquent pas la disponibilité. Le serveur refuse les demandes incompatibles lors de la confirmation. Le planning représente les nuits, du jour d’arrivée inclus au jour de départ exclu.

Le compte client n’a pas de route pour lister ses séjours dans cette API. Le formulaire utilise donc le numéro communiqué par l’hôtel. Seules les consommations du séjour validé par le serveur sont affichées. **Encaisser** enregistre un paiement déjà reçu, sans passerelle bancaire.

## Organisation du code

- `src/main.ts` configure les routes, les gardes et la restauration de session.
- `src/app/core` regroupe les types des réponses Java, le client HTTP, l’état partagé et les formats. La constante `currency` de `format.ts` contrôle le libellé monétaire sans conversion des montants.
- `src/app/features` contient la connexion, le tableau de bord, le graphique, le planning, les listes et le profil.
- `src/app/shared` contient les fiches, formulaires, confirmations et icônes.
- `src/app/demo` isole les données fictives et la simulation des opérations. Les statistiques d’exemple incluent un historique synthétique. Les règles de la simulation sont simplifiées.
- `src/styles.css` définit les couleurs et l’adaptation mobile. Les polices et les icônes sont embarquées avec le projet.

## Compilation et vérification

- `npm run build` produit les fichiers statiques dans `dist/rivage/browser`. En production, le serveur web doit transmettre les URL `/api/**` à Spring Boot. La navigation utilise des URL avec `#`.
- `npm run build:demo` génère `dist/Rivage-Demo.html`, un aperçu hors ligne de l’application Angular avec les ressources intégrées.
- `npx playwright install chromium` puis `npm test` lancent les tests d’interface sur la démo. Le port 4200 doit être disponible. La variable `CHROME_BIN` permet d’indiquer un navigateur Chromium installé.
- Le scénario de `tests/spring.spec.ts` crée des comptes, des données et une facture. Il s’exécute seulement si les variables `RIVAGE_TEST_DB=jetable`, `RIVAGE_TEST_ADMIN` et `RIVAGE_TEST_PASSWORD` sont définies. Utiliser uniquement une instance de test vide sur le port 8080, avec un administrateur initial, et jamais la base réelle de l’hôtel.
