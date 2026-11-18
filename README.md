# PharmaCare V5 — JDBC + MySQL

Java Swing + JDBC + MySQL, en suivant les tables du MLD dans `docs/merise/MLD.md`.

## Installation sur Mac

1. Conserver une sauvegarde du dépôt / faire un commit V4.
2. Copier les fichiers de ce dossier dans votre dépôt `pharmacie-app` **sans effacer le dossier `.git`**.
3. Copier `mysql-connector-j-26.10.0.jar` (déjà installé localement dans votre dossier `lib`) dans le dossier `lib/` du projet. Ce fichier n'est pas inclus dans le ZIP (dépendance tierce).
4. Vérifier que le script `sql/pharmacie.sql` correspond au MLD retenu et importer au besoin : `/usr/local/mysql/bin/mysql -u root -p < sql/pharmacie.sql`.
5. `cp db.properties.example db.properties` puis remplir `db.password` localement. Ne jamais publier ce fichier.
6. Lancer `./setup-admin.sh` dans le Terminal afin de créer un utilisateur avec un mot de passe personnel (10+ caractères).
7. Lancer `./run.sh`, connecter-vous avec ce nouvel utilisateur.

## Architecture

- `DBConnection` : config JDBC.
- `UserDAO` / `PasswordUtil` / `Session` : authentification SQL et hash PBKDF2.
- `MedicineStore`, `ClientStore`, `FournisseurStore`, `SaleStore`, `SupplyStore` : mêmes signatures qu'en V4 pour préserver l'interface, mais le stockage se fait maintenant avec **PreparedStatement**.
- Vente et approvisionnement utilisent `commit` et `rollback` (atomicité).
- Les `ArrayList` restantes sont des listes temporaires pour afficher des résultats JDBC ou constituer le panier; elles ne sont plus la base de données.

### Limites à connaître

- L'écran Approvisionnement ajoute une ligne à la fois (schéma MLD autorise plusieurs lignes par approvisionnement). Il enregistre bien `prix_unitaire_achat`.
- Le MLD ne possède pas la colonne `stock_apres` dans les lignes d'approvisionnement; l'interface d'historique n'affiche donc plus de faux stock historique.
- L'écran Clients regroupe nom/prénom dans le même champ pour compatibilité V4; les noms composés devraient à terme être saisis avec deux champs séparés.
- Le client d'une vente peut être NULL d'après le MLD; l'interface demande encore un client par souci de simplicité. À améliorer.
- Ce paquet a été **compilé**, mais pas testé contre votre serveur MySQL local; faites les tests CRUD et rollback sur votre Mac avant de considérer la V5 terminée.
