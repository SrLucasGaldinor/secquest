CREATE TABLE atividade (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    categoria VARCHAR NOT NULL CHECK (categoria IN ('ESTUDO', 'LEITURA', 'PROJETO')),
    nome VARCHAR(100) NOT NULL,
    unidade VARCHAR,
    total INTEGER,
    feito INTEGER NOT NULL DEFAULT 0 CHECK (feito >= 0),
    estimativa_minutos INTEGER,
    concluida BOOLEAN NOT NULL DEFAULT FALSE,
    criada_em TIMESTAMP WITH TIME ZONE NOT NULL,
    concluida_em TIMESTAMP WITH TIME ZONE
);
