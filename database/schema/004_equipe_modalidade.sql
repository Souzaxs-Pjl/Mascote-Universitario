CREATE TABLE equipe_modalidade (
    id BIGINT NOT NULL AUTO_INCREMENT,
    equipe_id BIGINT NOT NULL,
    modalidade_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_equipe_modalidade
        UNIQUE (equipe_id, modalidade_id),
    CONSTRAINT fk_equipe_modalidade_equipe
        FOREIGN KEY (equipe_id)
        REFERENCES equipe (id),
    CONSTRAINT fk_equipe_modalidade_modalidade
        FOREIGN KEY (modalidade_id)
        REFERENCES modalidade (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
