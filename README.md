# PharmaCare — Gestion d'une pharmacie (V2)

Application de bureau **Java Swing** : prototype fonctionnel en mémoire, avant intégration MySQL/JDBC et validation du MLD MERISE.

## Démarrage sur macOS (VS Code)

Prérequis : JDK 17+ installé.

```sh
chmod +x run.sh
./run.sh
```

Compte de démonstration : `admin` / `admin123` (**uniquement pour les tests locaux**).

## Modules disponibles

- **Connexion / déconnexion** : vérification locale de démonstration.
- **Tableau de bord** : nombre de médicaments, clients et fournisseurs, alertes de stock faible.
- **Médicaments** : afficher, rechercher, ajouter, modifier, supprimer ; contrôles sur prix et quantités.
- **Clients** : afficher, rechercher par nom ou identifiant, ajouter, modifier, supprimer ; nom obligatoire, contrôle simple de l'e-mail.
- **Fournisseurs** : mêmes opérations et validations que Clients.
- **Ventes / Stock** : pages réservées pour les prochaines versions.

Les données de `MedicineStore`, `ClientStore` et `FournisseurStore` sont **temporaires** : elles sont réinitialisées à chaque redémarrage. Les noms et coordonnées des clients/fournisseurs sont **fictifs**. Il n'y a **pas encore** de base MySQL, JDBC, PreparedStatement ou authentification sécurisée. Les opérations de suppression ne vérifient pas encore les relations avec les ventes/approvisionnements.

## Organisation du code

- `Main` : point d'entrée.
- `LoginFrame`, `MainFrame`, `DashboardPanel`, `MedicinePanel`, `ContactPanel` : interfaces Swing.
- `Medicine`, `Client`, `Fournisseur` : modèles.
- `MedicineStore`, `ClientStore`, `FournisseurStore` : persistance *provisoire* en mémoire.
- `Theme` : couleurs et composants communs (`#006876`, `#F7F9FB`, blanc).

`ContactPanel` réutilise un écran commun pour Clients et Fournisseurs. L'intégration SQL exigera l'introduction de DAO JDBC, l'alignement des champs avec le MLD et le remplacement des appels aux `*Store`.

## Mise à jour du dépôt GitHub existant

1. **Ne créez pas de nouveau dépôt.** Ouvrez le dépôt local `pharmacie-app` dans Finder (via GitHub Desktop).
2. Décompressez cette V2, ouvrez `pharmacie-app-ui` et copiez **son contenu** dans `pharmacie-app` (fusionnez/remplacez les fichiers de V1).
3. Vérifiez `./run.sh`, testez Clients et Fournisseurs.
4. GitHub Desktop : `Commit to main` avec `V2 - clients et fournisseurs`, puis `Push origin`.

Ne publiez jamais de fichiers contenant des identifiants MySQL ou mots de passe. L'enseignant demande l'application complète, le code source, le SQL, les documents MERISE et un rapport : V2 n'est pas encore une livraison finale.
