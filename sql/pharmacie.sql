-- PharmaCare - schema aligne sur les tables CONTENIR / COMPORTER du schema MLD graphique (18/11/2026)
-- MySQL 8.0.16+ recommande pour CHECK.
-- Ce script NE SUPPRIME aucune base/table existante.
CREATE DATABASE IF NOT EXISTS pharmacie CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pharmacie;

CREATE TABLE IF NOT EXISTS utilisateur (
  id_utilisateur INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  prenom VARCHAR(100) NOT NULL,
  login VARCHAR(100) NOT NULL UNIQUE,
  mot_de_passe_hash VARCHAR(255) NOT NULL,
  role VARCHAR(30) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS client (
  id_client INT AUTO_INCREMENT PRIMARY KEY,
  nom_client VARCHAR(100) NOT NULL,
  prenom_client VARCHAR(100) NOT NULL,
  telephone_client VARCHAR(20),
  email_client VARCHAR(150),
  adresse_client VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fournisseur (
  id_fournisseur INT AUTO_INCREMENT PRIMARY KEY,
  nom_fournisseur VARCHAR(150) NOT NULL,
  telephone_fournisseur VARCHAR(20),
  email_fournisseur VARCHAR(150),
  adresse_fournisseur VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS medicament (
  id_medicament INT AUTO_INCREMENT PRIMARY KEY,
  nom_medicament VARCHAR(150) NOT NULL,
  description TEXT,
  prix_vente_actuel DECIMAL(10,2) NOT NULL,
  quantite_stock INT NOT NULL DEFAULT 0,
  seuil_minimal INT NOT NULL DEFAULT 0,
  CONSTRAINT chk_med_prix CHECK (prix_vente_actuel >= 0),
  CONSTRAINT chk_med_stock CHECK (quantite_stock >= 0),
  CONSTRAINT chk_med_seuil CHECK (seuil_minimal >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vente (
  id_vente INT AUTO_INCREMENT PRIMARY KEY,
  date_vente DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  montant_total DECIMAL(12,2) NOT NULL DEFAULT 0,
  id_client INT NULL,
  id_utilisateur INT NOT NULL,
  CONSTRAINT chk_vente_montant CHECK (montant_total >= 0),
  CONSTRAINT fk_vente_client FOREIGN KEY (id_client) REFERENCES client(id_client) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_vente_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS approvisionnement (
  id_approvisionnement INT AUTO_INCREMENT PRIMARY KEY,
  date_approvisionnement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_fournisseur INT NOT NULL,
  id_utilisateur INT NOT NULL,
  CONSTRAINT fk_appro_fournisseur FOREIGN KEY (id_fournisseur) REFERENCES fournisseur(id_fournisseur) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_appro_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS contenir (
  id_vente INT NOT NULL,
  id_medicament INT NOT NULL,
  quantite_vendue INT NOT NULL,
  prix_unitaire_vente DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (id_vente, id_medicament),
  CONSTRAINT chk_lv_quantite CHECK (quantite_vendue > 0),
  CONSTRAINT chk_lv_prix CHECK (prix_unitaire_vente >= 0),
  CONSTRAINT fk_lv_vente FOREIGN KEY (id_vente) REFERENCES vente(id_vente) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_lv_medicament FOREIGN KEY (id_medicament) REFERENCES medicament(id_medicament) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS comporter (
  id_approvisionnement INT NOT NULL,
  id_medicament INT NOT NULL,
  quantite_recue INT NOT NULL,
  prix_unitaire_achat DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (id_approvisionnement, id_medicament),
  CONSTRAINT chk_la_quantite CHECK (quantite_recue > 0),
  CONSTRAINT chk_la_prix CHECK (prix_unitaire_achat >= 0),
  CONSTRAINT fk_la_appro FOREIGN KEY (id_approvisionnement) REFERENCES approvisionnement(id_approvisionnement) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_la_medicament FOREIGN KEY (id_medicament) REFERENCES medicament(id_medicament) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;
