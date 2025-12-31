-- =====================================================
-- Script SQL de Création des Tables
-- Système de Gestion de Réservations d'Événements
-- Généré automatiquement par Hibernate
-- =====================================================

-- Note: Ce script est généré automatiquement par Hibernate
-- lors de la première exécution avec spring.jpa.hibernate.ddl-auto=update
-- Il est fourni à titre documentaire pour comprendre la structure de la base de données

-- =====================================================
-- Table: USERS
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    date_inscription TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    telephone VARCHAR(30)
);

-- Index sur email pour les recherches rapides
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);

-- =====================================================
-- Table: EVENTS
-- =====================================================
CREATE TABLE IF NOT EXISTS events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titre VARCHAR(100) NOT NULL,
    description VARCHAR(1000),
    categorie VARCHAR(30) NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON',
    date_debut TIMESTAMP NOT NULL,
    date_fin TIMESTAMP NOT NULL,
    lieu VARCHAR(255) NOT NULL,
    ville VARCHAR(100) NOT NULL,
    capacite_max INTEGER NOT NULL,
    places_restantes INTEGER NOT NULL,
    prix_unitaire DOUBLE NOT NULL,
    image_url VARCHAR(500),
    organisateur_id BIGINT NOT NULL,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organisateur_id) REFERENCES users(id) ON DELETE RESTRICT
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_events_organisateur ON events(organisateur_id);
CREATE INDEX IF NOT EXISTS idx_events_categorie ON events(categorie);
CREATE INDEX IF NOT EXISTS idx_events_statut ON events(statut);
CREATE INDEX IF NOT EXISTS idx_events_date_debut ON events(date_debut);
CREATE INDEX IF NOT EXISTS idx_events_ville ON events(ville);

-- =====================================================
-- Table: RESERVATION
-- =====================================================
CREATE TABLE IF NOT EXISTS reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    evenement_id BIGINT NOT NULL,
    nombre_places INTEGER NOT NULL,
    montant_total DOUBLE NOT NULL,
    date_reservation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    code_reservation VARCHAR(16) NOT NULL UNIQUE,
    commentaire VARCHAR(500),
    FOREIGN KEY (utilisateur_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (evenement_id) REFERENCES events(id) ON DELETE CASCADE
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_reservation_utilisateur ON reservation(utilisateur_id);
CREATE INDEX IF NOT EXISTS idx_reservation_evenement ON reservation(evenement_id);
CREATE INDEX IF NOT EXISTS idx_reservation_code ON reservation(code_reservation);
CREATE INDEX IF NOT EXISTS idx_reservation_statut ON reservation(statut);

-- =====================================================
-- Contraintes de Validation
-- =====================================================

-- Contrainte: Le nombre de places dans une réservation doit être entre 1 et 10
ALTER TABLE reservation ADD CONSTRAINT chk_nombre_places 
    CHECK (nombre_places >= 1 AND nombre_places <= 10);

-- Contrainte: Les places restantes ne peuvent pas être négatives
ALTER TABLE events ADD CONSTRAINT chk_places_restantes 
    CHECK (places_restantes >= 0);

-- Contrainte: La capacité maximale doit être positive
ALTER TABLE events ADD CONSTRAINT chk_capacite_max 
    CHECK (capacite_max > 0);

-- Contrainte: Le prix unitaire doit être positif ou nul
ALTER TABLE events ADD CONSTRAINT chk_prix_unitaire 
    CHECK (prix_unitaire >= 0);

-- Contrainte: Le montant total doit être positif ou nul
ALTER TABLE reservation ADD CONSTRAINT chk_montant_total 
    CHECK (montant_total >= 0);

-- =====================================================
-- Données de Test (Optionnel)
-- =====================================================

-- Note: Les données de test sont initialisées automatiquement
-- par la classe DataInitializer.java au démarrage de l'application

-- =====================================================
-- Fin du Script
-- =====================================================

