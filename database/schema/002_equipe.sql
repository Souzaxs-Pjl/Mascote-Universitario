CREATE TABLE equipe (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    sigla VARCHAR(30),
    organizacao_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_equipe_organizacao
        FOREIGN KEY (organizacao_id)
        REFERENCES organizacao_esportiva (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
