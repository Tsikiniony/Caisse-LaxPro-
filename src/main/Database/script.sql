create database boisson;
\c boisson;

CREATE TABLE categorie (
    id_categorie SERIAL PRIMARY KEY,
    nom VARCHAR(50) NOT NULL UNIQUE
);

    CREATE TABLE produit (
        id_produit SERIAL PRIMARY KEY,
        nom VARCHAR(100) NOT NULL,
        id_categorie INT NOT NULL,
        prix NUMERIC(10,2) NOT NULL CHECK (prix >= 0),
        CONSTRAINT fk_produit_categorie
            FOREIGN KEY (id_categorie)
            REFERENCES categorie(id_categorie)
            ON DELETE RESTRICT
    );

CREATE TABLE stock (
    id_stock SERIAL PRIMARY KEY,
    id_produit INT NOT NULL UNIQUE,
    quantite_initiale INT NOT NULL CHECK (quantite_initiale >= 0),
    quantite_disponible INT NOT NULL CHECK (quantite_disponible >= 0),
    CONSTRAINT fk_stock_produit
        FOREIGN KEY (id_produit)
        REFERENCES produit(id_produit)
        ON DELETE CASCADE
);
ALTER TABLE stock ADD COLUMN quantite_initiale INT NOT NULL CHECK (quantite_initiale >= 0),

CREATE TABLE commande (
    id_commande SERIAL PRIMARY KEY,
    date_commande TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    statut VARCHAR(20) NOT NULL
        CHECK (statut IN ('EN_ATTENTE', 'VALIDEE'))
);


CREATE TABLE commande_detail (
    id_detail SERIAL PRIMARY KEY,
    id_commande INT NOT NULL,
    id_produit INT NOT NULL,
    quantite INT NOT NULL CHECK (quantite > 0),

    CONSTRAINT fk_detail_commande
        FOREIGN KEY (id_commande)
        REFERENCES commande(id_commande)
        ON DELETE CASCADE,

    CONSTRAINT fk_detail_produit
        FOREIGN KEY (id_produit)
        REFERENCES produit(id_produit)
        ON DELETE RESTRICT
);


TRUNCATE TABLE commande_detail RESTART IDENTITY CASCADE;
TRUNCATE TABLE commande RESTART IDENTITY CASCADE;
TRUNCATE TABLE stock RESTART IDENTITY CASCADE;
TRUNCATE TABLE produit RESTART IDENTITY CASCADE;
TRUNCATE TABLE categorie RESTART IDENTITY CASCADE;

--- Data ----
INSERT INTO categorie (id_categorie, nom) VALUES
(1, 'LIQUEURS'),
(3, 'BIERES'),
(4, 'SOFT'),
(5, 'WHISKYS'),
(6, 'VINS'),
(7, 'JUS STAR'),
(8, 'JUS NATUREL');


---produit
INSERT INTO produit (id_produit, nom, id_categorie, prix) VALUES
(1, 'Baileys Original', 1, 350000.00),
(2, 'Martini Blanco', 1, 250000.00),
(3, 'THB', 3, 10000.00),
(4, 'Beaufort', 3, 10000.00),
(5, 'Gold Blanche', 3, 10000.00),
(6, 'CocaCola', 7, 10000.00),
(7, 'Fanta orange', 7, 10000.00),
(8, 'Fanta passion', 7, 10000.00),
(9, 'Eau Vive', 4, 10000.00),
(10, 'Peche', 8, 15000.00),
(11, 'Grenadelle citronne', 8, 15000.00),
(12, 'Mangue', 8, 15000.00),
(14, 'Grenadelle simple', 8, 15000.00),
(13, 'Corossol', 8, 15000.00),
(15, 'Visy Gasy', 4, 10000.00),
(16, 'Red Label', 5, 300000.00),
(17, 'Black Label', 5, 400000.00),
(18, 'Double Black', 5, 500000.00),
(19, 'Gold Label', 5, 650000.00),
(20, 'Piloboka', 6, 45000.00),
(21, 'Matsiatra Blanc', 6, 45000.00),
(22, 'Matsiatra Rouge', 6, 45000.00),
(23, 'Bordeaux Pericoux', 1, 90000.00),
(24, 'Chateaux Pericoux Rousseau Bordeau', 6, 90000.00);

INSERT INTO stock (id_stock, id_produit, quantite_disponible, quantite_initiale) VALUES
(1, 1, 4, 4),
(2, 2, 6, 6),
(3, 3, 240, 240),
(4, 4, 96, 96),
(5, 5, 192, 192),
(6, 6, 48, 48),
(7, 7, 1, 1),
(8, 8, 1, 1),
(9, 9, 90, 90),
(10, 10, 3, 3),
(12, 12, 6, 6),
(13, 13, 7, 7),
(14, 14, 10, 10),
(15, 15, 0, 0),
(16, 16, 21, 21),
(17, 17, 25, 25),
(18, 18, 0, 0),
(19, 19, 8, 8),
(20, 20, 3, 3),
(21, 21, 6, 6),
(22, 22, 5, 5),
(23, 23, 6, 6),
(24, 24, 6, 6),
(11, 11, 5, 5);

