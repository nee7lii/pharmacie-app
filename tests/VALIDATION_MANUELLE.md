# PharmaCare V6 — Validation manuelle (Java Swing + MySQL)

Cette liste teste les exigences du cahier des charges. Réaliser les essais sur
une base de démonstration ou après sauvegarde. **Ne pas effacer la base utilisée
pour la démonstration.**

| Test | Résultat attendu | OK ? |
|---|---|---|
| Login incorrect | Connexion refusée, aucune session | ☐ |
| Login correct et Déconnexion | Accès au tableau de bord puis retour au login | ☐ |
| Médicaments : Ajouter / Modifier | Modifications visibles et persistantes après redémarrage | ☐ |
| Médicaments : Rechercher nom / ID | Liste filtrée correctement | ☐ |
| Médicaments : Supprimer un médicament non utilisé | Suppression enregistrée | ☐ |
| Médicaments : Supprimer un médicament déjà vendu | Refus, intégrité conservée | ☐ |
| Clients : Nom et Prénom séparés, CRUD / recherche | Les deux champs restent corrects | ☐ |
| Fournisseurs : CRUD / recherche | Opérations persistantes | ☐ |
| Suppression d'un client ayant une vente | Refus avec message explicite | ☐ |
| Vente : deux médicaments | Total = somme des quantités × prix | ☐ |
| Vente : client de passage | Vente sauvegardée sans client (`id_client IS NULL`) | ☐ |
| Vente : stock insuffisant | Refus ; stock et ventes inchangés | ☐ |
| Historique et détail de vente | Articles, quantités et total corrects | ☐ |
| Approvisionnement | Réception enregistrée ; stock augmenté | ☐ |
| Stock faible | Alerte affichée pour quantité sous le seuil | ☐ |
| Dashboard : six indicateurs | Médicaments, clients, fournisseurs, ventes, CA, faible | ☐ |
| Redémarrage de l'application | Données toujours présentes dans MySQL | ☐ |
| Connexion MySQL interrompue | Message d'erreur ; aucune exception Swing non gérée | ☐ |
| Installation sur Windows | `run.bat` fonctionne sur le poste de Yassine | ☐ |

## Vérifications SQL utiles

```sql
USE pharmacie;
SHOW TABLES;
SELECT COUNT(*) AS nb_medicaments FROM medicament;
SELECT COUNT(*) AS nb_clients FROM client;
SELECT COUNT(*) AS nb_fournisseurs FROM fournisseur;
SELECT COUNT(*) AS nb_ventes, COALESCE(SUM(montant_total),0) AS chiffre_affaires FROM vente;
SELECT nom_medicament, quantite_stock, seuil_minimal
FROM medicament WHERE quantite_stock < seuil_minimal;
```

**À ne pas confondre** : la compilation et les tests autonomes ne remplacent
pas les essais de bout en bout avec un vrai serveur MySQL.
