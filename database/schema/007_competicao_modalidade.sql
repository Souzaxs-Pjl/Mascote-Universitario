CREATE TABLE competicao_modalidade (
    id BIGINT NOT NULL AUTO_INCREMENT,
    competicao_id BIGINT NOT NULL,
    modalidade_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_competicao_modalidade
        UNIQUE (competicao_id, modalidade_id),
    CONSTRAINT fk_competicao_modalidade_competicao
        FOREIGN KEY (competicao_id)
        REFERENCES competicao (id),
    CONSTRAINT fk_competicao_modalidade_modalidade
        FOREIGN KEY (modalidade_id)
        REFERENCES modalidade (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
