CREATE TABLE partida (
    id BIGINT NOT NULL AUTO_INCREMENT,
    participacao_mandante_id BIGINT NOT NULL,
    participacao_visitante_id BIGINT NOT NULL,
    data_hora DATETIME,
    local VARCHAR(150),
    status VARCHAR(20) NOT NULL DEFAULT 'AGENDADA',
    placar_mandante INT,
    placar_visitante INT,
    PRIMARY KEY (id),
    CONSTRAINT ck_partida_participantes_diferentes
        CHECK (participacao_mandante_id <> participacao_visitante_id),
    CONSTRAINT fk_partida_participacao_mandante
        FOREIGN KEY (participacao_mandante_id)
        REFERENCES participacao_competicao (id),
    CONSTRAINT fk_partida_participacao_visitante
        FOREIGN KEY (participacao_visitante_id)
        REFERENCES participacao_competicao (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
