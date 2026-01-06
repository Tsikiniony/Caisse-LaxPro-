-- Migration: add quantite_initiale to stock and initialize from quantite_disponible
ALTER TABLE IF EXISTS stock
    ADD COLUMN IF NOT EXISTS quantite_initiale INT NOT NULL DEFAULT 0;

UPDATE stock
SET quantite_initiale = quantite_disponible
WHERE quantite_initiale = 0;

-- Optional: remove default if you prefer explicit values only
ALTER TABLE stock
    ALTER COLUMN quantite_initiale DROP DEFAULT;
