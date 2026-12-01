CREATE TABLE inscricao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    equipe_id BIGINT NOT NULL,
    competicao_id BIGINT NOT NULL,
    data_inscricao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    PRIMARY KEY (id),
    CONSTRAINT uk_inscricao_equipe_competicao
        UNIQUE (equipe_id, competicao_id),
    CONSTRAINT fk_inscricao_equipe
        FOREIGN KEY (equipe_id)
        REFERENCES equipe (id),
    CONSTRAINT fk_inscricao_competicao
        FOREIGN KEY (competicao_id)
        REFERENCES competicao (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
