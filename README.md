# PharmaCare — Gestion d'une pharmacie (V3)

Prototype Java Swing autonome **sans MySQL**. La version V3 ajoute le module de **ventes**, sur la base de V2 (connexion de démonstration, tableau de bord, médicaments, clients et fournisseurs). Interface en français, couleurs `#006876` / `#F7F9FB`.

## Démarrer sur Mac

Prérequis : Java JDK 17 ou plus récent (pas besoin de Maven ni de Git en ligne de commande).

```sh
chmod +x run.sh
./run.sh
```

Compte local de démonstration : `admin` / `admin123`. **Ce n'est pas une authentification sécurisée.**

## V3 — Gestion des ventes

- Sélection du **client** et d'un **médicament** existant.
- Saisie de quantité, ajout au panier, suppression de ligne et panier vide.
- Calcul automatique des sous-totaux et du montant total (en DH).
- Contrôle du stock disponible, y compris les quantités déjà présentes dans le panier.
- **Valider la vente** : toutes les quantités sont vérifiées avant tout changement ; puis l'historique est ajouté et le stock est décrémenté en mémoire.
- **Historique des ventes** : numéro, date, client, montant ; sélection d'une vente pour consulter ses lignes.
- Un médicament ou un client utilisé dans une vente ne peut plus être supprimé pendant la session.

### Test manuel conseillé

1. Login `admin` / `admin123`, puis ouvrir **Ventes**.
2. Ajouter 2 unités de Paracétamol et 1 unité d'Amoxicilline : total initial attendu **63,00 DH** (avec les données de départ, sans modification des prix).
3. Valider ; consulter l'historique puis **Médicaments** : les stocks initiaux 45 et 5 passent à 43 et 4.
4. Tenter une quantité supérieure au stock : le message de refus apparaît, sans vente enregistrée.
5. Vérifier que les clients/médicaments liés à une vente ne peuvent plus être supprimés.
6. Fermer et relancer l'application : les données reviennent à leur état initial (**comportement provisoire voulu**).

## Structure

- `src/pharmacie/Sale.java` : modèles Vente et Ligne de vente, prix historique et total.
- `src/pharmacie/SaleStore.java` : enregistrement provisoire en mémoire ; contrôles avant mise à jour du stock.
- `src/pharmacie/SalePanel.java` : panier et historique, sans SQL dans les écrans.
- `src/pharmacie/MedicineStore.java`, `ClientStore.java` : données fictives existantes.
- `src/pharmacie/MainFrame.java` : navigation vers Ventes.
- `run.sh` : compilation et lancement directs.

## Limites / prochaine étape

- **Aucune connexion MySQL/JDBC/PreparedStatement** à ce stade. À la fermeture, ventes et changements de stock sont perdus.
- Les vérifications de V3 simulent une vente atomique en mémoire ; la future version MySQL doit utiliser une **transaction JDBC avec `commit` et `rollback`** pour garantir la cohérence en cas d'erreur ou de concurrence.
- Le module **Stock / Approvisionnement** reste à développer (V4).
- Les noms de colonnes et clés étrangères devront être alignés avec le **MLD MERISE** du binôme.
- V3 n'est pas la livraison finale exigée par le professeur.

## Mettre à jour le dépôt GitHub existant

1. Décompresser cette archive et copier **le contenu** de `pharmacie-app-ui/` dans le dépôt local `pharmacie-app/` (fusionner les dossiers et remplacer les fichiers de même nom).
2. Ouvrir `pharmacie-app` dans VS Code ; exécuter `./run.sh`.
3. Tester le module Ventes, puis dans GitHub Desktop : **Commit to main** (`V3 - gestion des ventes`) et **Push origin**.
4. Ne pas ajouter de mots de passe MySQL ni de fichiers de configuration secrets à GitHub.
