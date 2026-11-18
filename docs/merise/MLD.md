# MLD — PharmaCare (noms des tables selon le schéma graphique du binôme)

Conventions : **PK** = clé primaire ; **FK** = clé étrangère ; **NULL** = association facultative.

- UTILISATEUR(**id_utilisateur**, nom, prenom, login, mot_de_passe_hash, role)
- CLIENT(**id_client**, nom_client, prenom_client, telephone_client, email_client, adresse_client)
- FOURNISSEUR(**id_fournisseur**, nom_fournisseur, telephone_fournisseur, email_fournisseur, adresse_fournisseur)
- MEDICAMENT(**id_medicament**, nom_medicament, description, prix_vente_actuel, quantite_stock, seuil_minimal)
- VENTE(**id_vente**, date_vente, montant_total, id_client [FK, NULL] → CLIENT.id_client, id_utilisateur [FK] → UTILISATEUR.id_utilisateur)
- APPROVISIONNEMENT(**id_approvisionnement**, date_approvisionnement, id_fournisseur [FK] → FOURNISSEUR.id_fournisseur, id_utilisateur [FK] → UTILISATEUR.id_utilisateur)
- CONTENIR(**id_vente** [FK] → VENTE.id_vente, **id_medicament** [FK] → MEDICAMENT.id_medicament, quantite_vendue, prix_unitaire_vente)
- COMPORTER(**id_approvisionnement** [FK] → APPROVISIONNEMENT.id_approvisionnement, **id_medicament** [FK] → MEDICAMENT.id_medicament, quantite_recue, prix_unitaire_achat)

Les deux tables de lignes ont des clés primaires composées des deux identifiants en gras.

## Conversion des associations du MCD

- ACHETER : CLIENT (0,N) — VENTE (0,1) : FK `id_client` facultative dans VENTE.
- EFFECTUER_VENTE : UTILISATEUR (0,N) — VENTE (1,1) : FK `id_utilisateur` obligatoire dans VENTE.
- ENREGISTRER_APPRO : UTILISATEUR (0,N) — APPROVISIONNEMENT (1,1) : FK `id_utilisateur` obligatoire dans APPROVISIONNEMENT.
- FOURNIR : FOURNISSEUR (0,N) — APPROVISIONNEMENT (1,1) : FK `id_fournisseur` obligatoire dans APPROVISIONNEMENT.
- CONTENIR : VENTE (1,N) — MEDICAMENT (0,N) : table CONTENIR avec quantité et prix de vente.
- COMPORTER : APPROVISIONNEMENT (1,N) — MEDICAMENT (0,N) : table COMPORTER avec quantité reçue et prix d'achat.

## Remarques importantes

- Les types SQL, tailles des VARCHAR, auto-incrément, règles ON DELETE/UPDATE et contraintes CHECK sont des choix techniques d'implémentation et non des attributs spécifiés par le MCD.
- Les cardinalités minimum (1,N) des lignes d'une vente/approvisionnement doivent aussi être garanties par la logique applicative et une transaction : créer au moins une ligne avant de valider l'opération.
- L'enregistrement d'une vente et la diminution du stock doivent être atomiques (COMMIT/ROLLBACK). Idem pour l'approvisionnement et l'augmentation du stock.
- Le schéma n'inclut pas le champ `categorie` de V4 : l'application devra utiliser `description` du MCD. `prenom_client` devra être pris en compte.
- Ne pas stocker des mots de passe en clair ; ne pas versionner `db.properties` ni utiliser le compte root dans une application livrée.
