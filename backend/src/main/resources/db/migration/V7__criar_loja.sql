-- O preço pago fica na compra: mudar o catálogo não reescreve o histórico. O saldo é calculado.
CREATE TABLE compra_bonus (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bonus_id VARCHAR(20) NOT NULL,
    preco INTEGER NOT NULL CHECK (preco >= 0),
    comprado_em DATE NOT NULL,
    usado_minutos INTEGER NOT NULL DEFAULT 0 CHECK (usado_minutos >= 0)
);

CREATE TABLE badge_comprado (
    badge_id VARCHAR(30) PRIMARY KEY,
    preco INTEGER NOT NULL CHECK (preco >= 0),
    comprado_em DATE NOT NULL,
    equipado BOOLEAN NOT NULL DEFAULT FALSE
);

-- Linha usada como trava (SELECT ... FOR UPDATE) nas operações que mexem em saldo, fila e conquistas.
INSERT INTO app_meta (chave, valor) VALUES ('trava_loja', '1');
