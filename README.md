# PharmaCare — Application de gestion de pharmacie

Prototype **Java Swing** (sans base de données pour l'instant), conçu pour être connecté plus tard à **MySQL/JDBC** en fonction du MLD MERISE final.

## Démarrer sur macOS dans VS Code

1. Installer un JDK 17 ou supérieur.
2. Ouvrir ce dossier dans VS Code.
3. Ouvrir un terminal dans VS Code et exécuter :

```sh
chmod +x run.sh
./run.sh
```

Compte de démonstration : `admin` / `admin123`. **Ne pas utiliser ces identifiants en production.**

## Ce qui fonctionne actuellement

- Connexion/déconnexion locale en mode démonstration.
- Barre latérale avec 6 rubriques.
- Tableau de bord : nombre de médicaments et alertes de stock faible.
- Médicaments : liste, recherche par ID ou nom, ajout, modification, suppression, validation.
- Identité visuelle inspirée du thème fourni : `#006876`, `#F7F9FB`, blanc, `#191C1E`.

## Pas encore développé

- Clients, fournisseurs, ventes, approvisionnements, stock, indicateurs réels.
- Authentification sécurisée, comptes utilisateurs, rôles et persistance.
- JDBC, transactions, PreparedStatement, base SQL, tests d'intégration.

Les données sont dans `MedicineStore` en mémoire et **disparaissent à la fermeture**. Ne pas confondre le prototype avec l'application finale demandée par l'enseignant.

## Organisation

`Main` démarre l'application. `LoginFrame`, `MainFrame`, `DashboardPanel` et `MedicinePanel` représentent les vues Swing. `Medicine` est un modèle. `MedicineStore` représente un stockage provisoire. `Theme` centralise les couleurs. Le stockage temporaire sera remplacé par une couche DAO/JDBC, sans réécrire les vues.

## GitHub

Décompresser le ZIP, copier son **contenu** dans le dossier local du dépôt `pharmacie-app` déjà cloné, puis commit/push avec GitHub Desktop. Ne jamais ajouter de mot de passe ou de fichier `db.properties`.
