CREATE TABLE vinculo_atleta_equipe (
    id BIGINT NOT NULL AUTO_INCREMENT,
    atleta_id BIGINT NOT NULL,
    equipe_id BIGINT NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    PRIMARY KEY (id),
    CONSTRAINT fk_vinculo_atleta
        FOREIGN KEY (atleta_id)
        REFERENCES atleta (id),
    CONSTRAINT fk_vinculo_equipe
        FOREIGN KEY (equipe_id)
        REFERENCES equipe (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
