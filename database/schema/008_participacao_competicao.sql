CREATE TABLE participacao_competicao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    equipe_id BIGINT NOT NULL,
    competicao_modalidade_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_participacao_equipe_modalidade
        UNIQUE (equipe_id, competicao_modalidade_id),
    CONSTRAINT fk_participacao_equipe
        FOREIGN KEY (equipe_id)
        REFERENCES equipe (id),
    CONSTRAINT fk_participacao_competicao_modalidade
        FOREIGN KEY (competicao_modalidade_id)
        REFERENCES competicao_modalidade (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
