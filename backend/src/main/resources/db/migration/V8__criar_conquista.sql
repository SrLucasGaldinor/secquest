-- Conquista desbloqueada nunca é revogada. avisada = a tela já mostrou o aviso.
CREATE TABLE conquista (
    id VARCHAR(30) PRIMARY KEY,
    desbloqueada_em DATE NOT NULL,
    avisada BOOLEAN NOT NULL DEFAULT FALSE
);
