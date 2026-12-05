# PharmaCare — Gestion d'une pharmacie

Application de bureau développée en **Java Swing**, **JDBC** et **MySQL** dans le cadre d'un projet universitaire conçu avec la méthode **MERISE**.

## 1. Fonctionnalités

- Connexion et déconnexion des utilisateurs.
- Gestion des médicaments, clients et fournisseurs (ajout, modification, suppression, recherche).
- Enregistrement des ventes avec plusieurs médicaments, calcul du total et historique.
- **Export des factures au format PDF** à partir des ventes enregistrées.
- Gestion des approvisionnements, du stock et des alertes de stock faible.
- Tableau de bord : médicaments, clients, fournisseurs, ventes, chiffre d'affaires et alertes.

## 2. Prérequis

- **JDK 17 ou supérieur** (commandes `java` et `javac` disponibles).
- **MySQL Server 8 ou supérieur**, installé et démarré.
- Le pilote MySQL Connector/J est déjà fourni dans `lib/`.

## 3. Installation (première utilisation)

Ouvrir un terminal à la racine du projet (dossier contenant `run.bat` et `run.sh`). Sous Windows, ouvrir le dossier dans l'Explorateur, saisir `cmd` dans la barre d'adresse, puis valider.

**1. Initialiser la base de données**

Windows (CMD) :

```cmd
mysql -u root -p < sql\pharmacie.sql
```

macOS / Linux :

```bash
mysql -u root -p < sql/pharmacie.sql
```

Saisir le mot de passe du compte **MySQL**. Si la commande `mysql` n'est pas reconnue, utiliser son chemin complet ou importer `sql/pharmacie.sql` dans MySQL Workbench.

**2. Configurer MySQL**

Windows (CMD) :

```cmd
copy db.properties.example db.properties
notepad db.properties
```

macOS / Linux :

```bash
cp db.properties.example db.properties
```

Ouvrir `db.properties` et renseigner `db.url`, `db.user` et `db.password` avec les paramètres de **votre** serveur MySQL. Ce fichier privé ne doit pas être publié.

**3. Créer le compte administrateur (une seule fois)**

| Windows (CMD) | macOS / Linux |
|---|---|
| `setup-admin.bat` | `./setup-admin.sh` |

Saisir un identifiant (par défaut : `admin`) et choisir un mot de passe de **6 caractères minimum**. Ce compte sert à la connexion à PharmaCare et non à MySQL.

## 4. Exécuter PharmaCare

| Windows (CMD) | macOS / Linux |
|---|---|
| `run.bat` | `./run.sh` |

Les scripts compilent le code et ouvrent l'écran de connexion. Pour les utilisations suivantes, démarrer MySQL puis lancer uniquement le script de démarrage.

**Créer une facture PDF :** aller dans **Ventes → Historique des ventes**, sélectionner une vente, cliquer sur **Exporter la facture PDF**, puis choisir le fichier de destination. Le PDF peut ensuite être imprimé.

## 5. Structure du projet

```text
src/pharmacie/          Code source Java Swing et JDBC
sql/pharmacie.sql       Script MySQL (8 tables)
lib/                    Pilote JDBC MySQL
docs/merise/            Diagrammes MCD, MCT, MLD et MOT
run.bat / run.sh        Démarrage (Windows / macOS)
setup-admin.bat / .sh   Création du compte administrateur
db.properties.example   Modèle de configuration locale
```
