-- Dia perfeito congelado: depois de ganho, editar uma sessão não tira os circuitos.
CREATE TABLE dia_perfeito (
    data DATE PRIMARY KEY,
    circuitos INTEGER NOT NULL CHECK (circuitos > 0),
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL
);
