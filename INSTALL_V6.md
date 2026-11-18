# Mise à jour de V5 vers PharmaCare V6 (sans perte de données)

**Important :** Cette mise à jour porte sur le CODE Java et la documentation.
Aucune modification SQL ni réinitialisation de données n'est nécessaire.

1. Conserver le dépôt `pharmacie-app` tel qu'il est et créer une nouvelle branche
   `v6-app` dans GitHub Desktop à partir de `main`. **Ne pas écraser `.git/`.**
2. Fermer l'application PharmaCare si elle est ouverte.
3. Décompresser `pharmacie-app-v6.zip` dans `Downloads`.
4. Copier le **contenu** du dossier `pharmacie-app-v6/` vers le dossier local
   `pharmacie-app/` du dépôt. Fusionner les dossiers `src/`, `tests/`, `docs/`
   et remplacer les fichiers de code portant les mêmes noms.
5. **Conserver impérativement** :
   - `.git/` (historique GitHub),
   - `db.properties` (mot de passe MySQL **local**),
   - la base MySQL `pharmacie` (pas de DROP ni de script à réexécuter),
   - toutes vos images MCD/MCT/MLD/MOT déjà ajoutées dans `docs/merise/`,
   - `lib/mysql-connector-j-26.10.0.jar`.
6. Supprimer l'ancien `README_V4.txt` du dépôt local si encore présent
   (il annonce une démo en mémoire et est obsolète).
7. Dans VS Code Terminal :

   ```sh
   cd ~/Documents/GitHub/pharmacie-app
   ./tests/run-smoke-tests.sh
   ./run.sh
   ```

8. Se connecter avec **l'Admin V5 existant** : ne pas relancer
   `setup-admin.sh`. Vérifier Dashboard (6 compteurs), Médicaments, Clients,
   Ventes, Stock. Le stock précédent doit être préservé.
9. Dans GitHub Desktop : `Changes` ne doit **jamais** contenir
   `db.properties` ; vérifier `db.properties.example` sans mot de passe.
10. Lorsque les tests sont satisfaisants, committer sur `v6-app`, publier la
    branche puis ouvrir une Pull Request vers `main`.

**Windows / Yassine :** après la fusion sur `main`, faire Pull dans GitHub
Desktop et lancer `run.bat` ; ne pas réinitialiser sa base locale MySQL.

## À faire séparément

Le MCD, le MCT, le MLD, le MOT, l'analyse des besoins, le dictionnaire des
données et le rapport final ne font **pas** partie de ce ZIP V6 : ils sont
préparés séparément par le binôme.
