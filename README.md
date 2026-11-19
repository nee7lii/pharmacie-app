# PharmaCare V6 — Gestion d'une pharmacie

Projet universitaire de gestion d'une pharmacie en **Java 17+ / Swing / JDBC / MySQL**.
Le code est compatible avec macOS, Linux et Windows. Le schéma SQL suit les tables
`CONTENIR` et `COMPORTER` du MLD de l'équipe.

## Nouveautés V6

- **Dashboard complet** : six indicateurs (médicaments, clients, fournisseurs,
  ventes, chiffre d'affaires et médicaments en stock faible) calculés dans MySQL,
  plus les alertes détaillées.
- **Gestion des erreurs améliorée** : messages JDBC compréhensibles sur les écrans,
  validation des formulaires, conservation des tableaux lors d'une erreur de lecture.
- **Clients** : nom et prénom séparés pour respecter la table `client` du MLD.
- **Ventes** : client de passage autorisé (`id_client = NULL`), panier multi-articles,
  total automatique, historique, transaction et contrôle du stock.
- **Approvisionnements** : transactions, vérification de dépassement du stock,
  historique MySQL.
- Retrait des messages de démonstration V4 et de la documentation obsolète.

Les données ne sont **pas** en mémoire : elles sont conservées dans MySQL.

## Prérequis

1. JDK 17 ou plus récent : `java -version` et `javac -version`.
2. Serveur MySQL 8+ actif, port 3306 (ou adapter `db.url`).
3. Pilote `lib/mysql-connector-j-26.10.0.jar` fourni dans ce dépôt.
4. Configuration locale `db.properties` (jamais envoyée sur GitHub).

## Installation sur macOS / Linux

À la racine du dépôt :

```sh
# PREMIÈRE installation UNIQUEMENT ; ne recrée pas les données existantes.
/usr/local/mysql/bin/mysql -u root -p < sql/pharmacie.sql
# Si mysql est sur le PATH : mysql -u root -p < sql/pharmacie.sql
cp db.properties.example db.properties
```

Modifier `db.properties` avec les identifiants **MySQL locaux** (et ne pas le committer).

```sh
./setup-admin.sh   # Une seule fois par identifiant ; mot de passe distinct de MySQL
./run.sh           # Se connecter avec ce compte
```

**Si V5 fonctionne déjà sur votre Mac :** aucun réimport SQL, aucune création
supplémentaire de compte Admin n'est nécessaire. Garder votre `db.properties`
et votre base `pharmacie` : seul le code Java change.

## Installation sur Windows

Voir [README_WINDOWS.md](README_WINDOWS.md). Utiliser `setup-admin.bat` puis
`run.bat` dans **Invite de commandes (CMD)**. Chaque poste possède sa propre base
MySQL et son mot de passe local. GitHub ne synchronise pas les enregistrements SQL.

## Modules demandés dans le cahier des charges

- Connexion/déconnexion par login et mot de passe (`PasswordUtil` : PBKDF2).
- Médicaments : création, modification, suppression, recherche nom/ID, prix, stock.
- Clients et fournisseurs : création, modification, suppression, recherche.
- Ventes : client ou client de passage, panier multi-articles, somme automatique,
  historique et détail ; mise à jour du stock dans la même transaction JDBC.
- Stock : état, alertes sous seuil, réceptions de fournisseurs, historique.
- Tableau de bord : les six indicateurs requis + alertes.

Les opérations SQL sont paramétrées avec `PreparedStatement`.
Les ventes et les approvisionnements utilisent `commit()` / `rollback()`.

## Structure

- `src/pharmacie/` : classes Java, vues Swing, modèles et accès JDBC.
- `src/pharmacie/DashboardDAO.java` : indicateurs SQL et alertes.
- `src/pharmacie/UiErrors.java` : gestion centralisée des erreurs affichées.
- `sql/pharmacie.sql` : création non destructive des huit tables.
- `docs/merise/MLD.md` : notes MLD existantes. **Les diagrammes MERISE et le
  rapport sont gérés séparément par les membres du binôme ; non inclus ici.**
- `lib/` : pilote JDBC.
- `tests/` : tests autonomes et check-list de validation.

## Avant livraison

1. Valider les scénarios de `tests/VALIDATION_MANUELLE.md` sur votre Mac,
   puis tester l'installation fraîche sur Windows.
2. Exporter les diagrammes MCD, MCT, MLD et MOT dans `docs/merise/`.
3. Préparer Analyse des besoins, Dictionnaire des données, Rapport et Démonstration.
4. Garder `db.properties` exclu de Git (voir `.gitignore`).

**Attention :** ce dépôt ne contient pas de données de production, ni la base
MySQL de votre Mac, ni les mots de passe utilisateurs. Le script SQL utilise
`CREATE ... IF NOT EXISTS` et ne détruit pas les tables existantes.
