# PharmaCare — Gestion d'une pharmacie (V4)

Application de bureau **Java Swing** en français, thème médical (primaire `#006876`, fond `#F7F9FB`). V4 reprend V1–V3 et ajoute **Stock / Approvisionnements**.

## Lancement sur Mac

JDK 17 ou plus récent ; ni Maven ni Git en ligne de commande ne sont nécessaires.

```sh
chmod +x run.sh
./run.sh
```

Connexion locale de démonstration : `admin` / `admin123` (non sécurisée ; à remplacer par l'authentification JDBC).

## Fonctionnalités disponibles

- Login / déconnexion de démonstration.
- Médicaments : ajouter, modifier, supprimer, rechercher, alertes quantité sous seuil.
- Clients et fournisseurs : ajouter, modifier, supprimer et rechercher.
- Ventes : sélectionner le client et les médicaments, saisir les quantités, panier, total calculé, contrôle de stock, validation, historique et détails.
- Dashboard : médicaments, stock faible, clients, fournisseurs et alertes.
- **NOUVEAU — Stock / Approvisionnements :**
  - État du stock, avec lignes rouges quand `quantité < seuil`.
  - Choix d'un fournisseur, d'un médicament et d'une quantité reçue strictement positive.
  - Ajout automatique de la quantité reçue au stock, avec contrôle de dépassement entier.
  - Historique des réceptions (date, fournisseur, médicament, quantité, stock après réception).
  - Refus de suppression d'un médicament ou fournisseur utilisé dans une réception pendant la session.

## Test de V4 conseillé

1. Ouvrir **Médicaments** et noter le stock initial d'Amoxicilline (`5`, seuil `10` pour les données d'origine).
2. Aller dans **Stock → Nouvel approvisionnement** ; sélectionner **Distrib Pharma**, **Amoxicilline 1 g**, quantité `50` ; enregistrer.
3. Aller dans **Stock → État du stock** : le stock doit être `55`, état `OK` ; vérifier **Médicaments** et **Dashboard**.
4. Aller dans **Stock → Historique des approvisionnements** : une réception et son fournisseur doivent apparaître.
5. Essayer une quantité invalide : le formulaire n'autorise pas `0` ni les négatifs. Vérifier qu'une réception n'est pas créée lors d'une erreur.
6. Tester une vente après l'approvisionnement pour constater la diminution du nouveau stock.
7. Fermer et relancer : les données initiales reviennent (stockage provisoire en mémoire).

## Structure ajoutée

- `src/pharmacie/StockPanel.java` — 3 onglets Swing (inventaire, réception, historique).
- `src/pharmacie/Supply.java` — modèle d'une réception.
- `src/pharmacie/SupplyStore.java` — vérification et mise à jour du stock **en mémoire**.
- `MainFrame.java` — remplace la page Stock provisoire par la nouvelle interface.
- `MedicinePanel.java`, `ContactPanel.java` — empêchent certaines suppressions référencées par l'historique des réceptions.

## Important — pas encore le livrable final

Cette V4 n'utilise **ni MySQL ni JDBC**. Toute modification est perdue lorsque l'application se ferme. Après validation du MLD MERISE par les deux membres du groupe, remplacer les `*Store` temporaires par des DAO utilisant `PreparedStatement` et des transactions JDBC (`commit` / `rollback`) pour les ventes et les réceptions. Les identifiants et colonnes SQL dépendront du MLD final.

## Mise à jour de GitHub

Décompresser le ZIP, copier **le contenu** du dossier `pharmacie-app-ui/` dans le dépôt `pharmacie-app/`, fusionner `src` et remplacer les fichiers de même nom. Lancer `./run.sh`, tester, puis GitHub Desktop : Commit `V4 - gestion des stocks et approvisionnements`, Push origin.

Ne jamais publier les mots de passe MySQL ou `db.properties`.
