# PharmaCare V6 — Installation sous Windows

## Avant de commencer

- Installer le **JDK 17 ou plus récent**, MySQL Server 8+ et GitHub Desktop.
- Dans CMD, vérifier : `java -version` et `javac -version`.
- Accepter l'invitation GitHub au dépôt privé et cloner la branche `main`.
- Ouvrir CMD dans le dossier racine `pharmacie-app` (le même que `run.bat`).

## Première installation sur le poste Windows

1. Démarrer le service MySQL.
2. Créer la base et les tables, **uniquement sur une nouvelle installation** :

   ```cmd
   mysql -u root -p < sql\pharmacie.sql
   ```

   Si `mysql` est introuvable, employer le chemin complet de `mysql.exe` dans
   le dossier `bin` de l'installation MySQL.

3. Créer sa configuration locale, sans la publier sur GitHub :

   ```cmd
   copy db.properties.example db.properties
   notepad db.properties
   ```

   Renseigner `db.user` et `db.password` avec **ses propres** identifiants MySQL.

4. Créer le premier compte de l'application :

   ```cmd
   setup-admin.bat
   ```

   Choisir un mot de passe application de 10 caractères minimum, distinct du
   mot de passe MySQL.

5. Lancer l'application :

   ```cmd
   run.bat
   ```

6. Vérifier login, ajout d'un médicament, vente, approvisionnement et dashboard.

## Déjà installé ?

Après un `git pull`, garder le fichier `db.properties` local et la base existante.
Lancer seulement `run.bat`. Ne pas relancer `setup-admin.bat` pour le même login.

## Dépannage

- `javac not recognized` : installer le JDK et configurer le PATH.
- `Unknown database 'pharmacie'` : exécuter une fois `sql\pharmacie.sql`.
- `Access denied` : vérifier les identifiants dans `db.properties`.
- `Communications link failure` : démarrer MySQL et vérifier le port 3306.
- Driver manquant : vérifier `lib/mysql-connector-j-26.10.0.jar`.
- Ne jamais partager le mot de passe ou committer `db.properties`.

Le code et la structure SQL sont synchronisés par GitHub ; les **données de
MySQL restent locales** à chaque ordinateur.
