-- Base de données du projet : gestion des réservations de salles
DROP DATABASE IF EXISTS ReservationDB;
CREATE DATABASE ReservationDB;

-- Utilisateur utilisé par l'application (sans mot de passe)
CREATE USER IF NOT EXISTS 'projetds'@'localhost' IDENTIFIED BY '';
GRANT ALL PRIVILEGES ON ReservationDB.* TO 'projetds'@'localhost';
FLUSH PRIVILEGES;

USE ReservationDB;

CREATE TABLE utilisateur (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  motDePasse VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL
);

CREATE TABLE salle (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(100) NOT NULL,
  type VARCHAR(50),
  capacite INT,
  disponible BOOLEAN DEFAULT TRUE
);

CREATE TABLE reservation (
  id INT PRIMARY KEY AUTO_INCREMENT,
  idUtilisateur INT NOT NULL,
  idSalle INT NOT NULL,
  date DATE NOT NULL,
  heureDebut TIME NOT NULL,
  heureFin TIME NOT NULL,
  motif VARCHAR(255),
  statut VARCHAR(20) DEFAULT 'CONFIRMEE',
  FOREIGN KEY (idUtilisateur) REFERENCES utilisateur(id),
  FOREIGN KEY (idSalle) REFERENCES salle(id)
);

INSERT INTO utilisateur (nom, email, motDePasse, role) VALUES
 ('Admin', 'admin@ensa.ma', 'admin123', 'ADMIN'),
 ('Imane', 'imane@ensa.ma', '1234', 'USER'),
 ('Karim', 'karim@ensa.ma', '1234', 'USER');

INSERT INTO salle (nom, type, capacite, disponible) VALUES
 ('Salle A1', 'Cours', 40, TRUE),
 ('Salle B2', 'TP', 25, TRUE),
 ('Amphi 1', 'Amphi', 200, TRUE);
