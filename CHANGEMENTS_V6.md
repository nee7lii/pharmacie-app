# PharmaCare V6 — Journal des corrections

**Base** : ZIP V5 envoyé dans la conversation (`pharmacie-app-main.zip`).

| Correction | Fichiers concernés |
|---|---|
| Six KPI Dashboard : médicaments, clients, fournisseurs, ventes, chiffre d'affaires, stock faible | `DashboardPanel.java`, nouveau `DashboardDAO.java` |
| Alerte de stock chargée depuis MySQL | `DashboardDAO.java`, `DashboardPanel.java` |
| Suppression d'un texte de démonstration V4 | `MedicinePanel.java` |
| Gestion centralisée des erreurs UI, explication des erreurs MySQL fréquentes | nouveau `UiErrors.java`, `DataError.java`, panneaux et `MainFrame.java` |
| Formulaire Client : Nom / Prénom indépendants | `Client.java`, `ClientStore.java`, `ContactPanel.java`, `SalePanel.java` |
| Validation des formulaires et affichage des erreurs SQL sans vider les tableaux | `ContactPanel.java`, `MedicinePanel.java`, `SalePanel.java`, `StockPanel.java` |
| Vente avec client facultatif (MLD : `id_client` NULL), panier multi-produits | `SalePanel.java` |
| Confirmation de vente/réception avant rafraîchissement : éviter un faux message d'échec après COMMIT | `SalePanel.java`, `StockPanel.java` |
| Vérification de dépassement INT avant réception | `SupplyStore.java` |
| Sécurisation des totaux de quantités fusionnées du panier | `SaleStore.java` |
| Messages de code V3/V4 obsolètes retirés | `MedicineStore.java`, `Sale.java`, `Supply.java`, `StockPanel.java`, `MainFrame.java` |
| Scripts Mac : liste de sources temporaire supprimée même en cas d'erreur | `run.sh`, `setup-admin.sh` |
| Documentation V5/Windows actualisée, README V4 retiré | `README.md`, `README_WINDOWS.md`, suppression `README_V4.txt` |
| Tests automatiques sans MySQL + vérifications manuelles | `tests/` |

**Non modifié** : le script `sql/pharmacie.sql`, les tables `contenir` et
`comporter`, la configuration locale MySQL, et les documents MERISE existants.

## Vérifications réalisées dans l'environnement de préparation

- Compilation de toutes les classes avec `javac --release 17` : **OK**.
- Tests autonomes : PBKDF2, modèle client, total multi-lignes, erreurs SQL : **OK**.
- Tests JDBC simulés du Dashboard : six KPI et alertes : **OK**.
- Test visuel Swing sous écran virtuel : Dashboard avec six indicateurs : **OK**.

## Vérifications à effectuer sur les deux ordinateurs

- Connexion à un vrai serveur MySQL local, CRUD, ventes, approvisionnements,
  alertes, et exécution sous Windows (voir `tests/VALIDATION_MANUELLE.md`).
- Cette compilation ne garantit **pas** un résultat parfait dans toutes les
  configurations ; les tests de bout en bout restent indispensables.
