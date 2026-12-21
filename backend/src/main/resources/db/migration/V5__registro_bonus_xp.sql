-- XP extra da Loja, gravado no momento do registro. Registros antigos ficam com 0.
ALTER TABLE registro ADD COLUMN bonus_xp INTEGER NOT NULL DEFAULT 0 CHECK (bonus_xp >= 0);
